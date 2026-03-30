package com.enterprise.canteen.vo.excel;

import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ImportResultVO {

    private Integer totalCount;
    private Integer successCount;
    private Integer failCount;
    private List<String> errors;
}