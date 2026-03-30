package com.enterprise.canteen.dto.dish;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class DishUpdateRequest {

    @NotBlank(message = "dishCode cannot be blank")
    @Size(max = 64, message = "dishCode length cannot exceed 64")
    private String dishCode;

    @NotBlank(message = "dishName cannot be blank")
    @Size(max = 100, message = "dishName length cannot exceed 100")
    private String dishName;

    @NotNull(message = "categoryId cannot be null")
    private Long categoryId;

    @NotNull(message = "specId cannot be null")
    private Long specId;

    @NotNull(message = "price cannot be null")
    @DecimalMin(value = "0", inclusive = false, message = "price must be greater than 0")
    private BigDecimal price;

    @Size(max = 500, message = "description length cannot exceed 500")
    private String description;

    @Size(max = 255, message = "imageUrl length cannot exceed 255")
    private String imageUrl;

    @NotNull(message = "status cannot be null")
    @Min(value = 0, message = "status must be 0 or 1")
    @Max(value = 1, message = "status must be 0 or 1")
    private Integer status;
}