package com.enterprise.canteen.dto.category;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DishCategoryUpdateRequest {

    @NotBlank(message = "categoryCode cannot be blank")
    @Size(max = 64, message = "categoryCode length cannot exceed 64")
    private String categoryCode;

    @NotBlank(message = "categoryName cannot be blank")
    @Size(max = 100, message = "categoryName length cannot exceed 100")
    private String categoryName;

    @NotNull(message = "sortNo cannot be null")
    @Min(value = 0, message = "sortNo must be greater than or equal to 0")
    private Integer sortNo;

    @NotNull(message = "status cannot be null")
    @Min(value = 0, message = "status must be 0 or 1")
    @Max(value = 1, message = "status must be 0 or 1")
    private Integer status;

    @Size(max = 255, message = "remark length cannot exceed 255")
    private String remark;
}