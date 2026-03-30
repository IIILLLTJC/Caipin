package com.enterprise.canteen.strategy.impl;

import com.enterprise.canteen.entity.DishIngredient;
import com.enterprise.canteen.mapper.DishIngredientMapper;
import com.enterprise.canteen.mapper.DishMapper;
import com.enterprise.canteen.mapper.IngredientMapper;
import com.enterprise.canteen.strategy.BusinessProcessType;
import com.enterprise.canteen.strategy.DishIngredientImportStrategy;
import com.enterprise.canteen.strategy.context.ExcelImportContext;
import com.enterprise.canteen.strategy.support.AbstractExcelImportStrategy;
import com.enterprise.canteen.strategy.support.ImportExecutionSummary;
import com.enterprise.canteen.strategy.support.ImportRowResult;
import com.enterprise.canteen.strategy.support.ImportValidationSummary;
import com.enterprise.canteen.utils.CompletableFutureUtils;
import com.enterprise.canteen.utils.ExcelUtils;
import com.enterprise.canteen.vo.excel.ImportResultVO;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
public class DefaultDishIngredientImportStrategy extends AbstractExcelImportStrategy implements DishIngredientImportStrategy {

    private static final Long DEFAULT_OPERATOR = 0L;

    private final DishMapper dishMapper;
    private final IngredientMapper ingredientMapper;
    private final DishIngredientMapper dishIngredientMapper;
    private final TransactionTemplate transactionTemplate;

    @Qualifier("businessProcessExecutor")
    private final Executor businessProcessExecutor;

    @Override
    public BusinessProcessType getType() {
        return BusinessProcessType.DISH_INGREDIENT_IMPORT;
    }

    @Override
    public ImportResultVO process(ExcelImportContext context) {
        List<List<String>> rows = ExcelUtils.readRows(context.getFile());
        log.info("dish ingredient import async process started, totalRows={}, thread={}", rows.size() - 1, Thread.currentThread().getName());
        if (rows.size() <= 1) {
            return emptyResult();
        }

        List<CompletableFuture<ImportRowResult<DishIngredient>>> validationTasks = new ArrayList<>();
        Map<Long, Set<Long>> duplicateCheck = new HashMap<>();
        LocalDateTime now = LocalDateTime.now();

        for (int i = 1; i < rows.size(); i++) {
            List<String> row = rows.get(i);
            int rowNum = i + 1;
            validationTasks.add(CompletableFuture
                    .supplyAsync(() -> validateRow(row, rowNum, duplicateCheck, now), businessProcessExecutor)
                    .orTimeout(8, TimeUnit.SECONDS)
                    .handle((result, ex) -> {
                        if (ex == null) {
                            return result;
                        }
                        return ImportRowResult.failure(
                                rowNum,
                                List.of("row " + rowNum + ": "
                                        + CompletableFutureUtils.resolveMessage(ex, "dish ingredient import validation failed"))
                        );
                    }));
        }

        CompletableFuture<ImportValidationSummary<DishIngredient>> validationSummaryFuture = CompletableFuture
                .allOf(validationTasks.toArray(new CompletableFuture[0]))
                .thenApply(ignore -> aggregateValidationResults(validationTasks, rows.size() - 1));

        CompletableFuture<ImportExecutionSummary> executionSummaryFuture = validationSummaryFuture.thenCompose(summary -> {
            if (!summary.getErrors().isEmpty()) {
                log.info("dish ingredient import validation finished with errors, errorCount={}, thread={}", summary.getErrors().size(), Thread.currentThread().getName());
                return CompletableFuture.completedFuture(buildExecutionFailureSummary(summary.getErrors().size(), List.of()));
            }
            return CompletableFuture
                    .supplyAsync(() -> executeImport(summary.getValidRecords()), businessProcessExecutor)
                    .orTimeout(10, TimeUnit.SECONDS)
                    .exceptionally(ex -> buildExecutionFailureSummary(
                            summary.getTotalCount(),
                            List.of(CompletableFutureUtils.resolveMessage(ex, "dish ingredient import execution failed"))));
        });

        CompletableFuture<ImportResultVO> resultFuture = validationSummaryFuture
                .thenCombine(executionSummaryFuture, this::mergeImportResult);
        return CompletableFutureUtils.await(resultFuture, "dish ingredient import process failed");
    }

    private ImportRowResult<DishIngredient> validateRow(List<String> row, int rowNum, Map<Long, Set<Long>> duplicateCheck, LocalDateTime now) {
        log.info("dish ingredient import validating row={}, thread={}", rowNum, Thread.currentThread().getName());
        List<String> errors = new ArrayList<>();
        Long dishId = parseLong(getCell(row, 0), "dishId", rowNum, errors);
        Long ingredientId = parseLong(getCell(row, 1), "ingredientId", rowNum, errors);
        BigDecimal weight = parseBigDecimal(getCell(row, 2), "weight", rowNum, errors);
        String unit = getCell(row, 3);
        String remark = getCell(row, 4);

        if (dishId != null && dishMapper.selectById(dishId) == null) {
            errors.add("row " + rowNum + ": dishId does not exist");
        }
        if (ingredientId != null && ingredientMapper.selectById(ingredientId) == null) {
            errors.add("row " + rowNum + ": ingredientId does not exist");
        }
        if (weight != null && weight.compareTo(BigDecimal.ZERO) <= 0) {
            errors.add("row " + rowNum + ": weight must be greater than 0");
        }
        if (unit.isBlank()) {
            errors.add("row " + rowNum + ": unit cannot be blank");
        }
        if (dishId != null && ingredientId != null) {
            synchronized (duplicateCheck) {
                Set<Long> ingredientIds = duplicateCheck.computeIfAbsent(dishId, key -> new HashSet<>());
                if (!ingredientIds.add(ingredientId)) {
                    errors.add("row " + rowNum + ": duplicated ingredientId under the same dishId in file");
                }
            }
        }
        if (!errors.isEmpty()) {
            return ImportRowResult.failure(rowNum, errors);
        }

        DishIngredient config = new DishIngredient();
        config.setDishId(dishId);
        config.setIngredientId(ingredientId);
        config.setWeight(weight);
        config.setUnit(unit);
        config.setRemark(remark);
        config.setDeleted(0);
        config.setCreatedBy(DEFAULT_OPERATOR);
        config.setUpdatedBy(DEFAULT_OPERATOR);
        config.setCreatedTime(now);
        config.setUpdatedTime(now);
        return ImportRowResult.success(rowNum, config);
    }

    private ImportExecutionSummary executeImport(List<DishIngredient> configs) {
        log.info("dish ingredient import executing async batch, recordCount={}, thread={}", configs.size(), Thread.currentThread().getName());
        return transactionTemplate.execute(status -> {
            Map<Long, List<DishIngredient>> grouped = new LinkedHashMap<>();
            for (DishIngredient config : configs) {
                grouped.computeIfAbsent(config.getDishId(), key -> new ArrayList<>()).add(config);
            }
            for (Map.Entry<Long, List<DishIngredient>> entry : grouped.entrySet()) {
                dishIngredientMapper.logicalDeleteByDishId(entry.getKey(), DEFAULT_OPERATOR);
                for (DishIngredient config : entry.getValue()) {
                    dishIngredientMapper.insert(config);
                }
            }
            log.info("dish ingredient import execution finished, recordCount={}, thread={}", configs.size(), Thread.currentThread().getName());
            return buildExecutionSuccessSummary(configs.size());
        });
    }
}