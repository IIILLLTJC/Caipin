package com.enterprise.canteen.mapper;

import com.enterprise.canteen.entity.DishNutrition;
import org.apache.ibatis.annotations.Param;

public interface DishNutritionMapper {

    DishNutrition selectByDishId(@Param("dishId") Long dishId);

    int insert(DishNutrition dishNutrition);

    int updateByDishId(DishNutrition dishNutrition);
}