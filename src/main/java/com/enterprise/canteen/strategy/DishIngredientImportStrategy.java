package com.enterprise.canteen.strategy;

import com.enterprise.canteen.strategy.context.ExcelImportContext;
import com.enterprise.canteen.vo.excel.ImportResultVO;

public interface DishIngredientImportStrategy extends BusinessProcessStrategy<ExcelImportContext, ImportResultVO> {
}