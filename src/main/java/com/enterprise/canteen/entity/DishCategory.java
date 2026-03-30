package com.enterprise.canteen.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class DishCategory {

    private Long id;
    private String categoryCode;
    private String categoryName;
    private Integer sortNo;
    private Integer status;
    private String remark;
    private Long createdBy;
    private LocalDateTime createdTime;
    private Long updatedBy;
    private LocalDateTime updatedTime;
    private Integer deleted;
}