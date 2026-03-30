package com.enterprise.canteen.controller;

import com.enterprise.canteen.common.auth.PermissionConstants;
import com.enterprise.canteen.common.auth.RequirePermission;
import com.enterprise.canteen.common.result.Result;
import com.enterprise.canteen.service.DishNutritionService;
import com.enterprise.canteen.vo.nutrition.DishNutritionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/dish/items/{dishId}/nutrition")
@RequirePermission(PermissionConstants.NUTRITION_VIEW)
public class DishNutritionController {

    private final DishNutritionService dishNutritionService;

    @PostMapping("/calculate")
    @RequirePermission(PermissionConstants.NUTRITION_CALCULATE)
    public Result<DishNutritionVO> calculate(@PathVariable Long dishId) {
        return Result.success(dishNutritionService.calculate(dishId));
    }

    @GetMapping
    public Result<DishNutritionVO> getByDishId(@PathVariable Long dishId) {
        return Result.success(dishNutritionService.getByDishId(dishId));
    }
}