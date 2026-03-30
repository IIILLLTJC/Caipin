package com.enterprise.canteen.vo.dish;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DishVO {

    private Long id;
    private String dishCode;
    private String dishName;
    private Long categoryId;
    private String categoryName;
    private Long specId;
    private String specName;
    private BigDecimal price;
    private String description;
    private String imageUrl;
    private Integer status;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}