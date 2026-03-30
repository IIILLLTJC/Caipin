package com.enterprise.canteen.vo.excel;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class DishIngredientExportVO {

    private String dishName;
    private String ingredientName;
    private BigDecimal weight;
    private String unit;
    private String remark;
}