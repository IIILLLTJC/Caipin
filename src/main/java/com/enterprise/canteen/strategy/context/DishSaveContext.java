package com.enterprise.canteen.strategy.context;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DishSaveContext {

    private Long dishId;
    private String dishCode;
    private String dishName;
    private Long categoryId;
    private Long specId;
    private BigDecimal price;
    private String description;
    private String imageUrl;
    private Integer status;
}