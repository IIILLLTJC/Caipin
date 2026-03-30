package com.enterprise.canteen.strategy.support;

import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ImportExecutionSummary {

    private Integer successCount;
    private Integer failCount;
    private List<String> errors;
}