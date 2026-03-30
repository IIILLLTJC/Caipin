package com.enterprise.canteen.dto.ingredient;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class IngredientCreateRequest {

    @NotBlank(message = "ingredientCode cannot be blank")
    @Size(max = 64, message = "ingredientCode length cannot exceed 64")
    private String ingredientCode;

    @NotBlank(message = "ingredientName cannot be blank")
    @Size(max = 100, message = "ingredientName length cannot exceed 100")
    private String ingredientName;

    @NotBlank(message = "unit cannot be blank")
    @Size(max = 32, message = "unit length cannot exceed 32")
    private String unit;

    @NotNull(message = "status cannot be null")
    @Min(value = 0, message = "status must be 0 or 1")
    @Max(value = 1, message = "status must be 0 or 1")
    private Integer status;
}