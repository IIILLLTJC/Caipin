package com.enterprise.canteen.strategy.impl;

import com.enterprise.canteen.entity.Dish;
import com.enterprise.canteen.mapper.DishCategoryMapper;
import com.enterprise.canteen.mapper.DishMapper;
import com.enterprise.canteen.mapper.DishSpecMapper;
import com.enterprise.canteen.strategy.BusinessProcessType;
import com.enterprise.canteen.strategy.DishImportStrategy;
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
public class DefaultDishImportStrategy extends AbstractExcelImportStrategy implements DishImportStrategy {

    private static final Long DEFAULT_OPERATOR = 0L;

    private final DishMapper dishMapper;
    private final DishCategoryMapper dishCategoryMapper;
    private final DishSpecMapper dishSpecMapper;
    private final TransactionTemplate transactionTemplate;

    @Qualifier("businessProcessExecutor")
    private final Executor businessProcessExecutor;

    @Override
    public BusinessProcessType getType() {
        return BusinessProcessType.DISH_IMPORT;
    }

    @Override
    public ImportResultVO process(ExcelImportContext context) {
        List<List<String>> rows = ExcelUtils.readRows(context.getFile());
        log.info("dish import async process started, totalRows={}, thread={}", rows.size() - 1, Thread.currentThread().getName());
        if (rows.size() <= 1) {
            return emptyResult();
        }

        List<CompletableFuture<ImportRowResult<Dish>>> validationTasks = new ArrayList<>();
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
                                        + CompletableFutureUtils.resolveMessage(ex, "dish import validation failed"))
                        );
                    }));
        }

        CompletableFuture<ImportValidationSummary<Dish>> validationSummaryFuture = CompletableFuture
                .allOf(validationTasks.toArray(new CompletableFuture[0]))
                .thenApply(ignore -> aggregateValidationResults(validationTasks, rows.size() - 1));

        CompletableFuture<ImportExecutionSummary> executionSummaryFuture = validationSummaryFuture.thenCompose(summary -> {
            if (!summary.getErrors().isEmpty()) {
                log.info("dish import validation finished with errors, errorCount={}, thread={}", summary.getErrors().size(), Thread.currentThread().getName());
                return CompletableFuture.completedFuture(buildExecutionFailureSummary(summary.getErrors().size(), List.of()));
            }
            return CompletableFuture
                    .supplyAsync(() -> executeImport(summary.getValidRecords()), businessProcessExecutor)
                    .orTimeout(10, TimeUnit.SECONDS)
                    .exceptionally(ex -> buildExecutionFailureSummary(
                            summary.getTotalCount(),
                            List.of(CompletableFutureUtils.resolveMessage(ex, "dish import execution failed"))));
        });

        CompletableFuture<ImportResultVO> resultFuture = validationSummaryFuture
                .thenCombine(executionSummaryFuture, this::mergeImportResult);
        return CompletableFutureUtils.await(resultFuture, "dish import process failed");
    }

    private ImportRowResult<Dish> validateRow(List<String> row, int rowNum, Set<String> fileCodes, LocalDateTime now) {
        log.info("dish import validating row={}, thread={}", rowNum, Thread.currentThread().getName());
        List<String> errors = new ArrayList<>();
        String dishCode = getCell(row, 0);
        String dishName = getCell(row, 1);
        Long categoryId = parseLong(getCell(row, 2), "categoryId", rowNum, errors);
        Long specId = parseLong(getCell(row, 3), "specId", rowNum, errors);
        BigDecimal price = parseBigDecimal(getCell(row, 4), "price", rowNum, errors);
        String description = getCell(row, 5);
        String imageUrl = getCell(row, 6);
        Integer status = parseInteger(getCell(row, 7), "status", rowNum, errors);

        synchronized (fileCodes) {
            if (!dishCode.isBlank() && !fileCodes.add(dishCode)) {
                errors.add("row " + rowNum + ": duplicated dishCode in file");
            }
        }
        if (dishCode.isBlank()) {
            errors.add("row " + rowNum + ": dishCode cannot be blank");
        }
        if (dishName.isBlank()) {
            errors.add("row " + rowNum + ": dishName cannot be blank");
        }
        if (price != null && price.compareTo(BigDecimal.ZERO) < 0) {
            errors.add("row " + rowNum + ": price cannot be negative");
        }
        if (status != null && status != 0 && status != 1) {
            errors.add("row " + rowNum + ": status must be 0 or 1");
        }
        if (!dishCode.isBlank() && dishMapper.selectByDishCode(dishCode) != null) {
            errors.add("row " + rowNum + ": dishCode already exists in database");
        }
        if (categoryId != null && dishCategoryMapper.selectById(categoryId) == null) {
            errors.add("row " + rowNum + ": categoryId does not exist");
        }
        if (specId != null && dishSpecMapper.selectById(specId) == null) {
            errors.add("row " + rowNum + ": specId does not exist");
        }
        if (!errors.isEmpty()) {
            return ImportRowResult.failure(rowNum, errors);
        }

        Dish dish = new Dish();
        dish.setDishCode(dishCode);
        dish.setDishName(dishName);
        dish.setCategoryId(categoryId);
        dish.setSpecId(specId);
        dish.setPrice(price);
        dish.setDescription(description);
        dish.setImageUrl(imageUrl);
        dish.setStatus(status == null ? 1 : status);
        dish.setDeleted(0);
        dish.setCreatedBy(DEFAULT_OPERATOR);
        dish.setUpdatedBy(DEFAULT_OPERATOR);
        dish.setCreatedTime(now);
        dish.setUpdatedTime(now);
        return ImportRowResult.success(rowNum, dish);
    }

    private ImportExecutionSummary executeImport(List<Dish> dishes) {
        log.info("dish import executing async batch, recordCount={}, thread={}", dishes.size(), Thread.currentThread().getName());
        return transactionTemplate.execute(status -> {
            for (Dish dish : dishes) {
                dishMapper.insert(dish);
            }
            log.info("dish import execution finished, recordCount={}, thread={}", dishes.size(), Thread.currentThread().getName());
            return buildExecutionSuccessSummary(dishes.size());
        });
    }
}