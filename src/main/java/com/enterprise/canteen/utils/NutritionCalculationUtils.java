package com.enterprise.canteen.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class NutritionCalculationUtils {

    public static final String BASIS_PER_100G = "PER_100G";
    public static final BigDecimal BASIS_WEIGHT = new BigDecimal("100");
    public static final int SCALE = 4;

    private NutritionCalculationUtils() {
    }

    public static BigDecimal zeroIfNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP) : value.setScale(SCALE, RoundingMode.HALF_UP);
    }

    public static BigDecimal calculateByPer100g(BigDecimal standardValue, BigDecimal weight) {
        return zeroIfNull(standardValue)
                .multiply(zeroIfNull(weight))
                .divide(BASIS_WEIGHT, SCALE, RoundingMode.HALF_UP);
    }
}