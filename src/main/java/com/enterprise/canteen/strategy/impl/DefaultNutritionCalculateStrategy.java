package com.enterprise.canteen.strategy.impl;

import com.enterprise.canteen.common.exception.BusinessException;
import com.enterprise.canteen.common.result.ResultCode;
import com.enterprise.canteen.entity.Dish;
import com.enterprise.canteen.entity.DishIngredient;
import com.enterprise.canteen.entity.DishNutrition;
import com.enterprise.canteen.entity.Ingredient;
import com.enterprise.canteen.entity.IngredientNutrition;
import com.enterprise.canteen.mapper.DishIngredientMapper;
import com.enterprise.canteen.mapper.DishMapper;
import com.enterprise.canteen.mapper.DishNutritionMapper;
import com.enterprise.canteen.mapper.IngredientMapper;
import com.enterprise.canteen.mapper.IngredientNutritionMapper;
import com.enterprise.canteen.strategy.BusinessProcessType;
import com.enterprise.canteen.strategy.NutritionCalculateStrategy;
import com.enterprise.canteen.strategy.context.NutritionCalculateContext;
import com.enterprise.canteen.strategy.support.NutritionContribution;
import com.enterprise.canteen.utils.CompletableFutureUtils;
import com.enterprise.canteen.utils.NutritionCalculationUtils;
import com.enterprise.canteen.vo.nutrition.DishNutritionVO;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Slf4j
@Component
@RequiredArgsConstructor
public class DefaultNutritionCalculateStrategy implements NutritionCalculateStrategy {

    private static final Long DEFAULT_OPERATOR = 0L;

    private final DishMapper dishMapper;
    private final DishIngredientMapper dishIngredientMapper;
    private final IngredientMapper ingredientMapper;
    private final IngredientNutritionMapper ingredientNutritionMapper;
    private final DishNutritionMapper dishNutritionMapper;
    private final TransactionTemplate transactionTemplate;

    @Qualifier("businessProcessExecutor")
    private final Executor businessProcessExecutor;

    @Override
    public BusinessProcessType getType() {
        return BusinessProcessType.NUTRITION_CALCULATE;
    }

    @Override
    public DishNutritionVO process(NutritionCalculateContext context) {
        Long dishId = context.getDishId();
        log.info("dish nutrition async process started, dishId={}, thread={}", dishId, Thread.currentThread().getName());

        CompletableFuture<Dish> dishFuture = CompletableFuture
                .supplyAsync(() -> validateDishExists(dishId), businessProcessExecutor)
                .orTimeout(5, TimeUnit.SECONDS)
                .handle((dish, ex) -> {
                    if (ex != null) {
                        throw new CompletionException(CompletableFutureUtils.toBusinessException(ex, "dish load failed"));
                    }
                    return dish;
                });

        CompletableFuture<List<DishIngredient>> ingredientConfigsFuture = CompletableFuture
                .supplyAsync(() -> loadDishIngredients(dishId), businessProcessExecutor)
                .orTimeout(5, TimeUnit.SECONDS)
                .exceptionally(ex -> {
                    throw new CompletionException(CompletableFutureUtils.toBusinessException(ex, "dish ingredient load failed"));
                });

        CompletableFuture<NutritionContribution> totalContributionFuture = ingredientConfigsFuture.thenCompose(configs -> {
            List<CompletableFuture<NutritionContribution>> contributionFutures = configs.stream()
                    .map(config -> CompletableFuture
                            .supplyAsync(() -> calculateContribution(config), businessProcessExecutor)
                            .orTimeout(5, TimeUnit.SECONDS)
                            .handle((contribution, ex) -> {
                                if (ex != null) {
                                    throw new CompletionException(CompletableFutureUtils.toBusinessException(
                                            ex,
                                            "nutrition calculation failed for ingredientId: " + config.getIngredientId()));
                                }
                                return contribution;
                            }))
                    .toList();

            return CompletableFuture
                    .allOf(contributionFutures.toArray(new CompletableFuture[0]))
                    .thenApply(ignore -> contributionFutures.stream()
                            .map(CompletableFuture::join)
                            .reduce(NutritionContribution.zero(), NutritionContribution::add));
        });

        CompletableFuture<DishNutritionVO> resultFuture = dishFuture
                .thenCombine(totalContributionFuture, Map::entry)
                .thenCompose(entry -> CompletableFuture
                        .supplyAsync(() -> saveDishNutrition(entry.getKey(), entry.getValue()), businessProcessExecutor)
                        .orTimeout(8, TimeUnit.SECONDS)
                        .handle((result, ex) -> {
                            if (ex != null) {
                                throw new CompletionException(CompletableFutureUtils.toBusinessException(ex, "dish nutrition save failed"));
                            }
                            return result;
                        }));

        return CompletableFutureUtils.await(resultFuture, "dish nutrition process failed");
    }

    private Dish validateDishExists(Long dishId) {
        log.info("dish nutrition loading dish, dishId={}, thread={}", dishId, Thread.currentThread().getName());
        Dish dish = dishMapper.selectById(dishId);
        if (dish == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "dish does not exist");
        }
        return dish;
    }

    private List<DishIngredient> loadDishIngredients(Long dishId) {
        log.info("dish nutrition loading ingredient configs, dishId={}, thread={}", dishId, Thread.currentThread().getName());
        List<DishIngredient> ingredientConfigs = dishIngredientMapper.selectByDishId(dishId);
        if (ingredientConfigs == null || ingredientConfigs.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "dish ingredient config is empty");
        }
        return ingredientConfigs;
    }

    private NutritionContribution calculateContribution(DishIngredient config) {
        log.info("dish nutrition calculating ingredient contribution, dishId={}, ingredientId={}, thread={}",
                config.getDishId(), config.getIngredientId(), Thread.currentThread().getName());
        Ingredient ingredient = ingredientMapper.selectById(config.getIngredientId());
        if (ingredient == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "ingredient does not exist for config id: " + config.getId());
        }
        if (config.getWeight() == null || config.getWeight().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "ingredient weight must be greater than 0 for ingredientId: " + config.getIngredientId());
        }

        IngredientNutrition nutrition = ingredientNutritionMapper.selectByIngredientId(config.getIngredientId());
        if (nutrition == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "ingredient nutrition standard is missing for ingredientId: " + config.getIngredientId());
        }
        if (!NutritionCalculationUtils.BASIS_PER_100G.equals(nutrition.getNutritionBasis())) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "unsupported nutrition basis for ingredientId: " + config.getIngredientId());
        }

        BigDecimal weight = config.getWeight();
        return NutritionContribution.builder()
                .totalEnergy(NutritionCalculationUtils.calculateByPer100g(nutrition.getEnergy(), weight))
                .totalProtein(NutritionCalculationUtils.calculateByPer100g(nutrition.getProtein(), weight))
                .totalFat(NutritionCalculationUtils.calculateByPer100g(nutrition.getFat(), weight))
                .totalCarbohydrate(NutritionCalculationUtils.calculateByPer100g(nutrition.getCarbohydrate(), weight))
                .totalSodium(NutritionCalculationUtils.calculateByPer100g(nutrition.getSodium(), weight))
                .totalCalcium(NutritionCalculationUtils.calculateByPer100g(nutrition.getCalcium(), weight))
                .totalIron(NutritionCalculationUtils.calculateByPer100g(nutrition.getIron(), weight))
                .totalVitaminC(NutritionCalculationUtils.calculateByPer100g(nutrition.getVitaminC(), weight))
                .totalDietaryFiber(NutritionCalculationUtils.calculateByPer100g(nutrition.getDietaryFiber(), weight))
                .build();
    }

    private DishNutritionVO saveDishNutrition(Dish dish, NutritionContribution contribution) {
        log.info("dish nutrition saving result, dishId={}, thread={}", dish.getId(), Thread.currentThread().getName());
        return transactionTemplate.execute(status -> {
            LocalDateTime now = LocalDateTime.now();
            DishNutrition existing = dishNutritionMapper.selectByDishId(dish.getId());
            DishNutrition nutritionResult = existing == null ? new DishNutrition() : existing;
            nutritionResult.setDishId(dish.getId());
            nutritionResult.setTotalEnergy(contribution.getTotalEnergy());
            nutritionResult.setTotalProtein(contribution.getTotalProtein());
            nutritionResult.setTotalFat(contribution.getTotalFat());
            nutritionResult.setTotalCarbohydrate(contribution.getTotalCarbohydrate());
            nutritionResult.setTotalSodium(contribution.getTotalSodium());
            nutritionResult.setTotalCalcium(contribution.getTotalCalcium());
            nutritionResult.setTotalIron(contribution.getTotalIron());
            nutritionResult.setTotalVitaminC(contribution.getTotalVitaminC());
            nutritionResult.setTotalDietaryFiber(contribution.getTotalDietaryFiber());
            nutritionResult.setDeleted(0);
            nutritionResult.setUpdatedBy(DEFAULT_OPERATOR);
            nutritionResult.setUpdatedTime(now);

            if (existing == null) {
                nutritionResult.setCreatedBy(DEFAULT_OPERATOR);
                nutritionResult.setCreatedTime(now);
                dishNutritionMapper.insert(nutritionResult);
            } else {
                dishNutritionMapper.updateByDishId(nutritionResult);
            }

            log.info("dish nutrition saved successfully, dishId={}, thread={}", dish.getId(), Thread.currentThread().getName());
            return DishNutritionVO.builder()
                    .id(nutritionResult.getId())
                    .dishId(dish.getId())
                    .dishCode(dish.getDishCode())
                    .dishName(dish.getDishName())
                    .totalEnergy(nutritionResult.getTotalEnergy())
                    .totalProtein(nutritionResult.getTotalProtein())
                    .totalFat(nutritionResult.getTotalFat())
                    .totalCarbohydrate(nutritionResult.getTotalCarbohydrate())
                    .totalSodium(nutritionResult.getTotalSodium())
                    .totalCalcium(nutritionResult.getTotalCalcium())
                    .totalIron(nutritionResult.getTotalIron())
                    .totalVitaminC(nutritionResult.getTotalVitaminC())
                    .totalDietaryFiber(nutritionResult.getTotalDietaryFiber())
                    .createdBy(nutritionResult.getCreatedBy())
                    .updatedBy(nutritionResult.getUpdatedBy())
                    .createdTime(nutritionResult.getCreatedTime())
                    .updatedTime(nutritionResult.getUpdatedTime())
                    .build();
        });
    }
}