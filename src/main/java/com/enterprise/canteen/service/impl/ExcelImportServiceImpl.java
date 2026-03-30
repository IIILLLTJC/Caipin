package com.enterprise.canteen.service.impl;

import com.enterprise.canteen.service.ExcelImportService;
import com.enterprise.canteen.strategy.BusinessProcessType;
import com.enterprise.canteen.strategy.context.ExcelImportContext;
import com.enterprise.canteen.strategy.factory.BusinessProcessStrategyFactory;
import com.enterprise.canteen.vo.excel.ImportResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class ExcelImportServiceImpl implements ExcelImportService {

    private final BusinessProcessStrategyFactory businessProcessStrategyFactory;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportResultVO importIngredients(MultipartFile file) {
        return businessProcessStrategyFactory.execute(
                BusinessProcessType.INGREDIENT_IMPORT,
                ExcelImportContext.builder().file(file).build());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportResultVO importDishes(MultipartFile file) {
        return businessProcessStrategyFactory.execute(
                BusinessProcessType.DISH_IMPORT,
                ExcelImportContext.builder().file(file).build());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportResultVO importDishIngredients(MultipartFile file) {
        return businessProcessStrategyFactory.execute(
                BusinessProcessType.DISH_INGREDIENT_IMPORT,
                ExcelImportContext.builder().file(file).build());
    }
}