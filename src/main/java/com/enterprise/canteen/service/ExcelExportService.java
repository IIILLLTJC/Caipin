package com.enterprise.canteen.service;

public interface ExcelExportService {

    byte[] exportDishes();

    byte[] exportIngredients();

    byte[] exportDishIngredients();

    byte[] exportDishNutrition();
}