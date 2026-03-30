package com.enterprise.canteen.vo.excel;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class DishNutritionExportVO {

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
}