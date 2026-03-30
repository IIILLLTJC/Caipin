package com.enterprise.canteen.dto.dishingredient;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.Data;

@Data
public class DishIngredientSaveRequest {

    @Valid
    @NotEmpty(message = "ingredientConfigs cannot be empty")
    private List<DishIngredientItemRequest> ingredientConfigs;
}