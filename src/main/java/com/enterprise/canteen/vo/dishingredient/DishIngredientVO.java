package com.enterprise.canteen.vo.dishingredient;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DishIngredientVO {

    private Long id;
    private Long dishId;
    private Long ingredientId;
    private String ingredientCode;
    private String ingredientName;
    private BigDecimal weight;
    private String unit;
    private String remark;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}