package com.enterprise.canteen.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class DishIngredient {

    private Long id;
    private Long dishId;
    private Long ingredientId;
    private BigDecimal weight;
    private String unit;
    private String remark;
    private Integer deleted;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}