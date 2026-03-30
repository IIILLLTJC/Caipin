package com.enterprise.canteen.vo.nutrition;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class IngredientNutritionVO {

    private Long id;
    private Long ingredientId;
    private String ingredientCode;
    private String ingredientName;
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
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}