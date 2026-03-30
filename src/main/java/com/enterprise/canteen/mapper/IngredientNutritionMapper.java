package com.enterprise.canteen.mapper;

import com.enterprise.canteen.entity.IngredientNutrition;
import org.apache.ibatis.annotations.Param;

public interface IngredientNutritionMapper {

    IngredientNutrition selectByIngredientId(@Param("ingredientId") Long ingredientId);

    int insert(IngredientNutrition ingredientNutrition);

    int updateByIngredientId(IngredientNutrition ingredientNutrition);
}