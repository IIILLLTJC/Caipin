package com.enterprise.canteen.dto.nutrition;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class IngredientNutritionCreateRequest {

    @NotBlank(message = "nutritionBasis cannot be blank")
    @Size(max = 32, message = "nutritionBasis length cannot exceed 32")
    private String nutritionBasis;

    @NotNull(message = "energy cannot be null")
    @DecimalMin(value = "0", inclusive = true, message = "energy cannot be negative")
    private BigDecimal energy;

    @NotNull(message = "protein cannot be null")
    @DecimalMin(value = "0", inclusive = true, message = "protein cannot be negative")
    private BigDecimal protein;

    @NotNull(message = "fat cannot be null")
    @DecimalMin(value = "0", inclusive = true, message = "fat cannot be negative")
    private BigDecimal fat;

    @NotNull(message = "carbohydrate cannot be null")
    @DecimalMin(value = "0", inclusive = true, message = "carbohydrate cannot be negative")
    private BigDecimal carbohydrate;

    @NotNull(message = "sodium cannot be null")
    @DecimalMin(value = "0", inclusive = true, message = "sodium cannot be negative")
    private BigDecimal sodium;

    @NotNull(message = "calcium cannot be null")
    @DecimalMin(value = "0", inclusive = true, message = "calcium cannot be negative")
    private BigDecimal calcium;

    @NotNull(message = "iron cannot be null")
    @DecimalMin(value = "0", inclusive = true, message = "iron cannot be negative")
    private BigDecimal iron;

    @NotNull(message = "vitaminC cannot be null")
    @DecimalMin(value = "0", inclusive = true, message = "vitaminC cannot be negative")
    private BigDecimal vitaminC;

    @NotNull(message = "dietaryFiber cannot be null")
    @DecimalMin(value = "0", inclusive = true, message = "dietaryFiber cannot be negative")
    private BigDecimal dietaryFiber;
}