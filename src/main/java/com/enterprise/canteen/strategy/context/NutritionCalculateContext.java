package com.enterprise.canteen.strategy.context;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class NutritionCalculateContext {

    private Long dishId;
}