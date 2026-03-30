package com.enterprise.canteen.service;

import com.enterprise.canteen.dto.nutrition.IngredientNutritionCreateRequest;
import com.enterprise.canteen.dto.nutrition.IngredientNutritionUpdateRequest;
import com.enterprise.canteen.vo.nutrition.IngredientNutritionVO;

public interface IngredientNutritionService {

    Long create(Long ingredientId, IngredientNutritionCreateRequest request);

    void update(Long ingredientId, IngredientNutritionUpdateRequest request);

    IngredientNutritionVO getByIngredientId(Long ingredientId);
}