package com.enterprise.canteen.strategy.support;

import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ImportRowResult<T> {

    private Integer rowNum;
    private T record;
    private List<String> errors;

    public static <T> ImportRowResult<T> success(int rowNum, T record) {
        return ImportRowResult.<T>builder()
                .rowNum(rowNum)
                .record(record)
                .errors(List.of())
                .build();
    }

    public static <T> ImportRowResult<T> failure(int rowNum, List<String> errors) {
        return ImportRowResult.<T>builder()
                .rowNum(rowNum)
                .errors(errors)
                .build();
    }

    public boolean hasErrors() {
        return errors != null && !errors.isEmpty();
    }
}