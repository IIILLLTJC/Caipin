package com.enterprise.canteen.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class IngredientNutrition {

    private Long id;
    private Long ingredientId;
    private String nutritionBasis;
    private BigDecimal energy;
    private BigDecimal protein;
    private BigDecimal fat;
    private BigDecimal carbohydrate;
    private BigDecimal sodium;
    private BigDecimal calcium;
    private BigDecimal iron;
    private BigDecimal vitaminC;
    private BigDecimal dietaryFiber;
    private Integer deleted;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}