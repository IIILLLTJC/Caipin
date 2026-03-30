package com.enterprise.canteen.service.impl;

import com.enterprise.canteen.mapper.ExcelMapper;
import com.enterprise.canteen.service.ExcelExportService;
import com.enterprise.canteen.utils.ExcelUtils;
import com.enterprise.canteen.vo.excel.DishExportVO;
import com.enterprise.canteen.vo.excel.DishIngredientExportVO;
import com.enterprise.canteen.vo.excel.DishNutritionExportVO;
import com.enterprise.canteen.vo.excel.IngredientExportVO;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ExcelExportServiceImpl implements ExcelExportService {

    private final ExcelMapper excelMapper;

    @Override
    public byte[] exportDishes() {
        List<DishExportVO> rows = excelMapper.selectDishExportList();
        return ExcelUtils.writeWorkbook(
                "dishes",
                Arrays.asList("dishCode", "dishName", "categoryName", "specName", "price", "status", "description", "imageUrl"),
                rows.stream().map(row -> rowOf(
                        row.getDishCode(),
                        row.getDishName(),
                        row.getCategoryName(),
                        row.getSpecName(),
                        row.getPrice(),
                        row.getStatus(),
                        row.getDescription(),
                        row.getImageUrl())).collect(Collectors.toList())
        );
    }

    @Override
    public byte[] exportIngredients() {
        List<IngredientExportVO> rows = excelMapper.selectIngredientExportList();
        return ExcelUtils.writeWorkbook(
                "ingredients",
                Arrays.asList("ingredientCode", "ingredientName", "unit", "status"),
                rows.stream().map(row -> rowOf(
                        row.getIngredientCode(),
                        row.getIngredientName(),
                        row.getUnit(),
                        row.getStatus())).collect(Collectors.toList())
        );
    }

    @Override
    public byte[] exportDishIngredients() {
        List<DishIngredientExportVO> rows = excelMapper.selectDishIngredientExportList();
        return ExcelUtils.writeWorkbook(
                "dish_ingredients",
                Arrays.asList("dishName", "ingredientName", "weight", "unit", "remark"),
                rows.stream().map(row -> rowOf(
                        row.getDishName(),
                        row.getIngredientName(),
                        row.getWeight(),
                        row.getUnit(),
                        row.getRemark())).collect(Collectors.toList())
        );
    }

    @Override
    public byte[] exportDishNutrition() {
        List<DishNutritionExportVO> rows = excelMapper.selectDishNutritionExportList();
        return ExcelUtils.writeWorkbook(
                "dish_nutrition",
                Arrays.asList("dishName", "totalEnergy", "totalProtein", "totalFat", "totalCarbohydrate", "totalSodium", "totalCalcium", "totalIron", "totalVitaminC", "totalDietaryFiber"),
                rows.stream().map(row -> rowOf(
                        row.getDishName(),
                        row.getTotalEnergy(),
                        row.getTotalProtein(),
                        row.getTotalFat(),
                        row.getTotalCarbohydrate(),
                        row.getTotalSodium(),
                        row.getTotalCalcium(),
                        row.getTotalIron(),
                        row.getTotalVitaminC(),
                        row.getTotalDietaryFiber())).collect(Collectors.toList())
        );
    }

    private List<Object> rowOf(Object... values) {
        return Arrays.asList(values);
    }
}