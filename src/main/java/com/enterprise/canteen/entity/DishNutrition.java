package com.enterprise.canteen.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class DishNutrition {

    private Long id;
    private Long dishId;
    private BigDecimal totalEnergy;
    private BigDecimal totalProtein;
    private BigDecimal totalFat;
    private BigDecimal totalCarbohydrate;
    private BigDecimal totalSodium;
    private BigDecimal totalCalcium;
    private BigDecimal totalIron;
    private BigDecimal totalVitaminC;
    private BigDecimal totalDietaryFiber;
    private Integer deleted;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}