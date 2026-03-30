package com.enterprise.canteen.dto.spec;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class DishSpecUpdateRequest {

    @NotBlank(message = "specCode cannot be blank")
    @Size(max = 64, message = "specCode length cannot exceed 64")
    private String specCode;

    @NotBlank(message = "specName cannot be blank")
    @Size(max = 100, message = "specName length cannot exceed 100")
    private String specName;

    @NotNull(message = "portionWeight cannot be null")
    @DecimalMin(value = "0", inclusive = false, message = "portionWeight must be greater than 0")
    private BigDecimal portionWeight;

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