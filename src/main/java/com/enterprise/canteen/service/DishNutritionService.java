package com.enterprise.canteen.service;

import com.enterprise.canteen.vo.nutrition.DishNutritionVO;

public interface DishNutritionService {

    DishNutritionVO calculate(Long dishId);

    DishNutritionVO getByDishId(Long dishId);
}