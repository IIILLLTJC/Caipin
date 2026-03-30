package com.enterprise.canteen.strategy.support;

import com.enterprise.canteen.vo.excel.ImportResultVO;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public abstract class AbstractExcelImportStrategy {

    protected ImportResultVO emptyResult() {
        return ImportResultVO.builder()
                .totalCount(0)
                .successCount(0)
                .failCount(0)
                .errors(List.of())
                .build();
    }

    protected String getCell(List<String> row, int index) {
        return index < row.size() ? row.get(index).trim() : "";
    }

    protected Long parseLong(String value, String fieldName, int rowNum, List<String> errors) {
        if (value == null || value.isBlank()) {
            errors.add("row " + rowNum + ": " + fieldName + " cannot be blank");
            return null;
        }
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException ex) {
            errors.add("row " + rowNum + ": " + fieldName + " must be an integer");
            return null;
        }
    }

    protected Integer parseInteger(String value, String fieldName, int rowNum, List<String> errors) {
        if (value == null || value.isBlank()) {
            errors.add("row " + rowNum + ": " + fieldName + " cannot be blank");
            return null;
        }
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException ex) {
            errors.add("row " + rowNum + ": " + fieldName + " must be an integer");
            return null;
        }
    }

    protected BigDecimal parseBigDecimal(String value, String fieldName, int rowNum, List<String> errors) {
        if (value == null || value.isBlank()) {
            errors.add("row " + rowNum + ": " + fieldName + " cannot be blank");
            return null;
        }
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException ex) {
            errors.add("row " + rowNum + ": " + fieldName + " must be a decimal number");
            return null;
        }
    }

    protected <T> ImportValidationSummary<T> aggregateValidationResults(List<CompletableFuture<ImportRowResult<T>>> futures, int totalCount) {
        List<ImportRowResult<T>> rowResults = futures.stream()
                .map(CompletableFuture::join)
                .collect(Collectors.toList());
        List<T> validRecords = rowResults.stream()
                .filter(result -> !result.hasErrors())
                .map(ImportRowResult::getRecord)
                .collect(Collectors.toList());
        List<String> errors = rowResults.stream()
                .filter(ImportRowResult::hasErrors)
                .flatMap(result -> result.getErrors().stream())
                .collect(Collectors.toList());
        return ImportValidationSummary.<T>builder()
                .totalCount(totalCount)
                .validRecords(validRecords)
                .errors(errors)
                .build();
    }

    protected ImportResultVO mergeImportResult(ImportValidationSummary<?> validationSummary, ImportExecutionSummary executionSummary) {
        List<String> validationErrors = validationSummary.getErrors();
        boolean hasValidationErrors = validationErrors != null && !validationErrors.isEmpty();
        return ImportResultVO.builder()
                .totalCount(validationSummary.getTotalCount())
                .successCount(hasValidationErrors ? 0 : executionSummary.getSuccessCount())
                .failCount(hasValidationErrors ? validationErrors.size() : executionSummary.getFailCount())
                .errors(hasValidationErrors ? validationErrors : executionSummary.getErrors())
                .build();
    }

    protected ImportExecutionSummary buildExecutionSuccessSummary(int totalCount) {
        return ImportExecutionSummary.builder()
                .successCount(totalCount)
                .failCount(0)
                .errors(List.of())
                .build();
    }

    protected ImportExecutionSummary buildExecutionFailureSummary(int failCount, List<String> errors) {
        return ImportExecutionSummary.builder()
                .successCount(0)
                .failCount(failCount)
                .errors(errors)
                .build();
    }
}