package com.enterprise.canteen.service.impl;

import com.enterprise.canteen.common.exception.BusinessException;
import com.enterprise.canteen.common.result.ResultCode;
import com.enterprise.canteen.entity.Dish;
import com.enterprise.canteen.entity.DishNutrition;
import com.enterprise.canteen.mapper.DishMapper;
import com.enterprise.canteen.mapper.DishNutritionMapper;
import com.enterprise.canteen.service.DishNutritionService;
import com.enterprise.canteen.strategy.BusinessProcessType;
import com.enterprise.canteen.strategy.context.NutritionCalculateContext;
import com.enterprise.canteen.strategy.factory.BusinessProcessStrategyFactory;
import com.enterprise.canteen.vo.nutrition.DishNutritionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DishNutritionServiceImpl implements DishNutritionService {

    private final DishMapper dishMapper;
    private final DishNutritionMapper dishNutritionMapper;
    private final BusinessProcessStrategyFactory businessProcessStrategyFactory;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DishNutritionVO calculate(Long dishId) {
        return businessProcessStrategyFactory.execute(
                BusinessProcessType.NUTRITION_CALCULATE,
                NutritionCalculateContext.builder().dishId(dishId).build());
    }

    @Override
    public DishNutritionVO getByDishId(Long dishId) {
        Dish dish = validateDishExists(dishId);
        DishNutrition nutrition = dishNutritionMapper.selectByDishId(dishId);
        if (nutrition == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "dish nutrition has not been calculated yet");
        }
        return DishNutritionVO.builder()
                .id(nutrition.getId())
                .dishId(dish.getId())
                .dishCode(dish.getDishCode())
                .dishName(dish.getDishName())
                .totalEnergy(nutrition.getTotalEnergy())
                .totalProtein(nutrition.getTotalProtein())
                .totalFat(nutrition.getTotalFat())
                .totalCarbohydrate(nutrition.getTotalCarbohydrate())
                .totalSodium(nutrition.getTotalSodium())
                .totalCalcium(nutrition.getTotalCalcium())
                .totalIron(nutrition.getTotalIron())
                .totalVitaminC(nutrition.getTotalVitaminC())
                .totalDietaryFiber(nutrition.getTotalDietaryFiber())
                .createdBy(nutrition.getCreatedBy())
                .updatedBy(nutrition.getUpdatedBy())
                .createdTime(nutrition.getCreatedTime())
                .updatedTime(nutrition.getUpdatedTime())
                .build();
    }

    private Dish validateDishExists(Long dishId) {
        Dish dish = dishMapper.selectById(dishId);
        if (dish == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "dish does not exist");
        }
        return dish;
    }
}