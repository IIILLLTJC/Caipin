package com.enterprise.canteen.dto.upload;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DishImageBindRequest {

    @NotBlank(message = "imageUrl cannot be blank")
    private String imageUrl;
}