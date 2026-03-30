package com.enterprise.canteen.strategy.impl;

import com.enterprise.canteen.entity.Ingredient;
import com.enterprise.canteen.mapper.IngredientMapper;
import com.enterprise.canteen.strategy.BusinessProcessType;
import com.enterprise.canteen.strategy.IngredientImportStrategy;
import com.enterprise.canteen.strategy.context.ExcelImportContext;
import com.enterprise.canteen.strategy.support.AbstractExcelImportStrategy;
import com.enterprise.canteen.strategy.support.ImportExecutionSummary;
import com.enterprise.canteen.strategy.support.ImportRowResult;
import com.enterprise.canteen.strategy.support.ImportValidationSummary;
import com.enterprise.canteen.utils.CompletableFutureUtils;
import com.enterprise.canteen.utils.ExcelUtils;
import com.enterprise.canteen.vo.excel.ImportResultVO;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Slf4j
@Component
@RequiredArgsConstructor
public class DefaultIngredientImportStrategy extends AbstractExcelImportStrategy implements IngredientImportStrategy {

    private static final Long DEFAULT_OPERATOR = 0L;

    private final IngredientMapper ingredientMapper;
    private final TransactionTemplate transactionTemplate;

    @Qualifier("businessProcessExecutor")
    private final Executor businessProcessExecutor;

    @Override
    public BusinessProcessType getType() {
        return BusinessProcessType.INGREDIENT_IMPORT;
    }

    @Override
    public ImportResultVO process(ExcelImportContext context) {
        List<List<String>> rows = ExcelUtils.readRows(context.getFile());
        log.info("ingredient import async process started, totalRows={}, thread={}", rows.size() - 1, Thread.currentThread().getName());
        if (rows.size() <= 1) {
            return emptyResult();
        }

        List<CompletableFuture<ImportRowResult<Ingredient>>> validationTasks = new ArrayList<>();
        Set<String> fileCodes = new HashSet<>();
        LocalDateTime now = LocalDateTime.now();

        for (int i = 1; i < rows.size(); i++) {
            List<String> row = rows.get(i);
            int rowNum = i + 1;
            validationTasks.add(CompletableFuture
                    .supplyAsync(() -> validateRow(row, rowNum, fileCodes, now), businessProcessExecutor)
                    .orTimeout(8, TimeUnit.SECONDS)
                    .handle((result, ex) -> {
                        if (ex == null) {
                            return result;
                        }
                        return ImportRowResult.failure(
                                rowNum,
                                List.of("row " + rowNum + ": "
                                        + CompletableFutureUtils.resolveMessage(ex, "ingredient import validation failed"))
                        );
                    }));
        }

        CompletableFuture<ImportValidationSummary<Ingredient>> validationSummaryFuture = CompletableFuture
                .allOf(validationTasks.toArray(new CompletableFuture[0]))
                .thenApply(ignore -> aggregateValidationResults(validationTasks, rows.size() - 1));

        CompletableFuture<ImportExecutionSummary> executionSummaryFuture = validationSummaryFuture.thenCompose(summary -> {
            if (!summary.getErrors().isEmpty()) {
                log.info("ingredient import validation finished with errors, errorCount={}, thread={}", summary.getErrors().size(), Thread.currentThread().getName());
                return CompletableFuture.completedFuture(buildExecutionFailureSummary(summary.getErrors().size(), List.of()));
            }
            return CompletableFuture
                    .supplyAsync(() -> executeImport(summary.getValidRecords()), businessProcessExecutor)
                    .orTimeout(10, TimeUnit.SECONDS)
                    .exceptionally(ex -> buildExecutionFailureSummary(
                            summary.getTotalCount(),
                            List.of(CompletableFutureUtils.resolveMessage(ex, "ingredient import execution failed"))));
        });

        CompletableFuture<ImportResultVO> resultFuture = validationSummaryFuture
                .thenCombine(executionSummaryFuture, this::mergeImportResult);
        return CompletableFutureUtils.await(resultFuture, "ingredient import process failed");
    }

    private ImportRowResult<Ingredient> validateRow(List<String> row, int rowNum, Set<String> fileCodes, LocalDateTime now) {
        log.info("ingredient import validating row={}, thread={}", rowNum, Thread.currentThread().getName());
        List<String> errors = new ArrayList<>();
        String ingredientCode = getCell(row, 0);
        String ingredientName = getCell(row, 1);
        String unit = getCell(row, 2);
        Integer status = parseInteger(getCell(row, 3), "status", rowNum, errors);

        synchronized (fileCodes) {
            if (!ingredientCode.isBlank() && !fileCodes.add(ingredientCode)) {
                errors.add("row " + rowNum + ": duplicated ingredientCode in file");
            }
        }
        if (ingredientCode.isBlank()) {
            errors.add("row " + rowNum + ": ingredientCode cannot be blank");
        }
        if (ingredientName.isBlank()) {
            errors.add("row " + rowNum + ": ingredientName cannot be blank");
        }
        if (unit.isBlank()) {
            errors.add("row " + rowNum + ": unit cannot be blank");
        }
        if (status != null && status != 0 && status != 1) {
            errors.add("row " + rowNum + ": status must be 0 or 1");
        }
        if (!ingredientCode.isBlank() && ingredientMapper.selectByIngredientCode(ingredientCode) != null) {
            errors.add("row " + rowNum + ": ingredientCode already exists in database");
        }
        if (!errors.isEmpty()) {
            return ImportRowResult.failure(rowNum, errors);
        }

        Ingredient ingredient = new Ingredient();
        ingredient.setIngredientCode(ingredientCode);
        ingredient.setIngredientName(ingredientName);
        ingredient.setUnit(unit);
        ingredient.setStatus(status == null ? 1 : status);
        ingredient.setDeleted(0);
        ingredient.setCreatedBy(DEFAULT_OPERATOR);
        ingredient.setUpdatedBy(DEFAULT_OPERATOR);
        ingredient.setCreatedTime(now);
        ingredient.setUpdatedTime(now);
        return ImportRowResult.success(rowNum, ingredient);
    }

    private ImportExecutionSummary executeImport(List<Ingredient> ingredients) {
        log.info("ingredient import executing async batch, recordCount={}, thread={}", ingredients.size(), Thread.currentThread().getName());
        return transactionTemplate.execute(status -> {
            for (Ingredient ingredient : ingredients) {
                ingredientMapper.insert(ingredient);
            }
            log.info("ingredient import execution finished, recordCount={}, thread={}", ingredients.size(), Thread.currentThread().getName());
            return buildExecutionSuccessSummary(ingredients.size());
        });
    }
}