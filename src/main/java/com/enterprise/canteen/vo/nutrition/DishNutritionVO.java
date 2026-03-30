package com.enterprise.canteen.vo.nutrition;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DishNutritionVO {

    private Long id;
    private Long dishId;
    private String dishCode;
    private String dishName;
    private BigDecimal totalEnergy;
    private BigDecimal totalProtein;
    private BigDecimal totalFat;
    private BigDecimal totalCarbohydrate;
    private BigDecimal totalSodium;
    private BigDecimal totalCalcium;
    private BigDecimal totalIron;
    private BigDecimal totalVitaminC;
    private BigDecimal totalDietaryFiber;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}