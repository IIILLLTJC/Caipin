package com.enterprise.canteen.strategy;

import com.enterprise.canteen.strategy.context.NutritionCalculateContext;
import com.enterprise.canteen.vo.nutrition.DishNutritionVO;

public interface NutritionCalculateStrategy extends BusinessProcessStrategy<NutritionCalculateContext, DishNutritionVO> {
}