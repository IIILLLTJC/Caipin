package com.enterprise.canteen.mapper;

import com.enterprise.canteen.vo.excel.DishExportVO;
import com.enterprise.canteen.vo.excel.DishIngredientExportVO;
import com.enterprise.canteen.vo.excel.DishNutritionExportVO;
import com.enterprise.canteen.vo.excel.IngredientExportVO;
import java.util.List;

public interface ExcelMapper {

    List<DishExportVO> selectDishExportList();

    List<IngredientExportVO> selectIngredientExportList();

    List<DishIngredientExportVO> selectDishIngredientExportList();

    List<DishNutritionExportVO> selectDishNutritionExportList();
}