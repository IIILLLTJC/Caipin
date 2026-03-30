package com.enterprise.canteen.vo.category;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DishCategoryVO {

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
}