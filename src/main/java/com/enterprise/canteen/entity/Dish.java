package com.enterprise.canteen.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class Dish {

    private Long id;
    private String dishCode;
    private String dishName;
    private Long categoryId;
    private Long specId;
    private BigDecimal price;
    private String description;
    private String imageUrl;
    private Integer status;
    private Integer deleted;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}