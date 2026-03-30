package com.enterprise.canteen.service;

import com.enterprise.canteen.dto.dishingredient.DishIngredientSaveRequest;
import com.enterprise.canteen.vo.dishingredient.DishIngredientVO;
import java.util.List;

public interface DishIngredientService {

    void saveForDish(Long dishId, DishIngredientSaveRequest request);

    List<DishIngredientVO> listByDishId(Long dishId);

    void deleteConfigItem(Long dishId, Long id);
}