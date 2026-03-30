package com.enterprise.canteen.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class DishSpec {

    private Long id;
    private String specCode;
    private String specName;
    private BigDecimal portionWeight;
    private Integer sortNo;
    private Integer status;
    private String remark;
    private Long createdBy;
    private LocalDateTime createdTime;
    private Long updatedBy;
    private LocalDateTime updatedTime;
    private Integer deleted;
}