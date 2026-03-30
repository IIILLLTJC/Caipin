package com.enterprise.canteen.strategy.support;

import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ImportValidationSummary<T> {

    private Integer totalCount;
    private List<T> validRecords;
    private List<String> errors;
}