package com.enterprise.canteen.vo.spec;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DishSpecVO {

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
}