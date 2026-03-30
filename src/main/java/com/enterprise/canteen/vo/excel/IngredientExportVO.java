package com.enterprise.canteen.vo.excel;

import lombok.Data;

@Data
public class IngredientExportVO {

    private String ingredientCode;
    private String ingredientName;
    private String unit;
    private Integer status;
}