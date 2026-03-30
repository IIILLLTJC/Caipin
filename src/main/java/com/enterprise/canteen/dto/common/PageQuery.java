package com.enterprise.canteen.dto.common;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class PageQuery {

    @Min(value = 1, message = "pageNum must be greater than or equal to 1")
    private Long pageNum = 1L;

    @Min(value = 1, message = "pageSize must be greater than or equal to 1")
    private Long pageSize = 10L;

    public Long getOffset() {
        return (pageNum - 1) * pageSize;
    }
}