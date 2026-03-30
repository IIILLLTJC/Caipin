package com.enterprise.canteen.service.impl;

import com.enterprise.canteen.common.exception.BusinessException;
import com.enterprise.canteen.common.result.ResultCode;
import com.enterprise.canteen.dto.nutrition.IngredientNutritionCreateRequest;
import com.enterprise.canteen.dto.nutrition.IngredientNutritionUpdateRequest;
import com.enterprise.canteen.entity.Ingredient;
import com.enterprise.canteen.entity.IngredientNutrition;
import com.enterprise.canteen.mapper.IngredientMapper;
import com.enterprise.canteen.mapper.IngredientNutritionMapper;
import com.enterprise.canteen.service.IngredientNutritionService;
import com.enterprise.canteen.utils.NutritionCalculationUtils;
import com.enterprise.canteen.vo.nutrition.IngredientNutritionVO;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class IngredientNutritionServiceImpl implements IngredientNutritionService {

    private static final Long DEFAULT_OPERATOR = 0L;

    private final IngredientMapper ingredientMapper;
    private final IngredientNutritionMapper ingredientNutritionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(Long ingredientId, IngredientNutritionCreateRequest request) {
        Ingredient ingredient = validateIngredientExists(ingredientId);
        validateNutritionBasis(request.getNutritionBasis());
        IngredientNutrition existing = ingredientNutritionMapper.selectByIngredientId(ingredientId);
        if (existing != null) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "ingredient nutrition already exists");
        }

        LocalDateTime now = LocalDateTime.now();
        IngredientNutrition nutrition = new IngredientNutrition();
        nutrition.setIngredientId(ingredient.getId());
        nutrition.setNutritionBasis(request.getNutritionBasis());
        nutrition.setEnergy(request.getEnergy());
        nutrition.setProtein(request.getProtein());
        nutrition.setFat(request.getFat());
        nutrition.setCarbohydrate(request.getCarbohydrate());
        nutrition.setSodium(request.getSodium());
        nutrition.setCalcium(request.getCalcium());
        nutrition.setIron(request.getIron());
        nutrition.setVitaminC(request.getVitaminC());
        nutrition.setDietaryFiber(request.getDietaryFiber());
        nutrition.setDeleted(0);
        nutrition.setCreatedBy(DEFAULT_OPERATOR);
        nutrition.setUpdatedBy(DEFAULT_OPERATOR);
        nutrition.setCreatedTime(now);
        nutrition.setUpdatedTime(now);
        ingredientNutritionMapper.insert(nutrition);
        return nutrition.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long ingredientId, IngredientNutritionUpdateRequest request) {
        Ingredient ingredient = validateIngredientExists(ingredientId);
        IngredientNutrition existing = getIngredientNutritionEntity(ingredientId);
        validateNutritionBasis(request.getNutritionBasis());

        existing.setIngredientId(ingredient.getId());
        existing.setNutritionBasis(request.getNutritionBasis());
        existing.setEnergy(request.getEnergy());
        existing.setProtein(request.getProtein());
        existing.setFat(request.getFat());
        existing.setCarbohydrate(request.getCarbohydrate());
        existing.setSodium(request.getSodium());
        existing.setCalcium(request.getCalcium());
        existing.setIron(request.getIron());
        existing.setVitaminC(request.getVitaminC());
        existing.setDietaryFiber(request.getDietaryFiber());
        existing.setUpdatedBy(DEFAULT_OPERATOR);
        existing.setUpdatedTime(LocalDateTime.now());
        ingredientNutritionMapper.updateByIngredientId(existing);
    }

    @Override
    public IngredientNutritionVO getByIngredientId(Long ingredientId) {
        Ingredient ingredient = validateIngredientExists(ingredientId);
        IngredientNutrition nutrition = getIngredientNutritionEntity(ingredientId);
        return toVO(ingredient, nutrition);
    }

    private Ingredient validateIngredientExists(Long ingredientId) {
        Ingredient ingredient = ingredientMapper.selectById(ingredientId);
        if (ingredient == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "ingredient does not exist");
        }
        return ingredient;
    }

    private IngredientNutrition getIngredientNutritionEntity(Long ingredientId) {
        IngredientNutrition nutrition = ingredientNutritionMapper.selectByIngredientId(ingredientId);
        if (nutrition == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "ingredient nutrition not found");
        }
        return nutrition;
    }

    private void validateNutritionBasis(String nutritionBasis) {
        if (!NutritionCalculationUtils.BASIS_PER_100G.equals(nutritionBasis)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "only PER_100G nutrition basis is supported currently");
        }
    }

    private IngredientNutritionVO toVO(Ingredient ingredient, IngredientNutrition nutrition) {
        return IngredientNutritionVO.builder()
                .id(nutrition.getId())
                .ingredientId(ingredient.getId())
                .ingredientCode(ingredient.getIngredientCode())
                .ingredientName(ingredient.getIngredientName())
                .nutritionBasis(nutrition.getNutritionBasis())
                .energy(nutrition.getEnergy())
                .protein(nutrition.getProtein())
                .fat(nutrition.getFat())
                .carbohydrate(nutrition.getCarbohydrate())
                .sodium(nutrition.getSodium())
                .calcium(nutrition.getCalcium())
                .iron(nutrition.getIron())
                .vitaminC(nutrition.getVitaminC())
                .dietaryFiber(nutrition.getDietaryFiber())
                .createdBy(nutrition.getCreatedBy())
                .updatedBy(nutrition.getUpdatedBy())
                .createdTime(nutrition.getCreatedTime())
                .updatedTime(nutrition.getUpdatedTime())
                .build();
    }
}