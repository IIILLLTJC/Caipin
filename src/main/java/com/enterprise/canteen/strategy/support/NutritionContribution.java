package com.enterprise.canteen.strategy.support;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class NutritionContribution {

    private BigDecimal totalEnergy;
    private BigDecimal totalProtein;
    private BigDecimal totalFat;
    private BigDecimal totalCarbohydrate;
    private BigDecimal totalSodium;
    private BigDecimal totalCalcium;
    private BigDecimal totalIron;
    private BigDecimal totalVitaminC;
    private BigDecimal totalDietaryFiber;

    public static NutritionContribution zero() {
        return NutritionContribution.builder()
                .totalEnergy(BigDecimal.ZERO)
                .totalProtein(BigDecimal.ZERO)
                .totalFat(BigDecimal.ZERO)
                .totalCarbohydrate(BigDecimal.ZERO)
                .totalSodium(BigDecimal.ZERO)
                .totalCalcium(BigDecimal.ZERO)
                .totalIron(BigDecimal.ZERO)
                .totalVitaminC(BigDecimal.ZERO)
                .totalDietaryFiber(BigDecimal.ZERO)
                .build();
    }

    public NutritionContribution add(NutritionContribution other) {
        return NutritionContribution.builder()
                .totalEnergy(this.totalEnergy.add(other.totalEnergy))
                .totalProtein(this.totalProtein.add(other.totalProtein))
                .totalFat(this.totalFat.add(other.totalFat))
                .totalCarbohydrate(this.totalCarbohydrate.add(other.totalCarbohydrate))
                .totalSodium(this.totalSodium.add(other.totalSodium))
                .totalCalcium(this.totalCalcium.add(other.totalCalcium))
                .totalIron(this.totalIron.add(other.totalIron))
                .totalVitaminC(this.totalVitaminC.add(other.totalVitaminC))
                .totalDietaryFiber(this.totalDietaryFiber.add(other.totalDietaryFiber))
                .build();
    }
}