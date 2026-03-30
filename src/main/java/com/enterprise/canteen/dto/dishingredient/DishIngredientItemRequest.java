package com.enterprise.canteen.dto.dishingredient;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class DishIngredientItemRequest {

    @NotNull(message = "ingredientId cannot be null")
    private Long ingredientId;

    @NotNull(message = "weight cannot be null")
    @DecimalMin(value = "0", inclusive = false, message = "weight must be greater than 0")
    private BigDecimal weight;

    @NotBlank(message = "unit cannot be blank")
    @Size(max = 32, message = "unit length cannot exceed 32")
    private String unit;

    @Size(max = 255, message = "remark length cannot exceed 255")
    private String remark;
}