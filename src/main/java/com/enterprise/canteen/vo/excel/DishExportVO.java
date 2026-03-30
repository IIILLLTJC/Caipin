package com.enterprise.canteen.vo.excel;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class DishExportVO {

    private String dishCode;
    private String dishName;
    private String categoryName;
    private String specName;
    private BigDecimal price;
    private Integer status;
    private String description;
    private String imageUrl;
}