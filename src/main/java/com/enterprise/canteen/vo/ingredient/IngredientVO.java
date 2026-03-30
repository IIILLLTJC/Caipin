package com.enterprise.canteen.vo.ingredient;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class IngredientVO {

    private Long id;
    private String ingredientCode;
    private String ingredientName;
    private String unit;
    private Integer status;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}