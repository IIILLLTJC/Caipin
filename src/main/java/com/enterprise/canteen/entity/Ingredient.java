package com.enterprise.canteen.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class Ingredient {

    private Long id;
    private String ingredientCode;
    private String ingredientName;
    private String unit;
    private Integer status;
    private Integer deleted;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}