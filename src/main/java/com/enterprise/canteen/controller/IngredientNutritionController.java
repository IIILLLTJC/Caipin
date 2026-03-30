package com.enterprise.canteen.controller;

import com.enterprise.canteen.common.auth.PermissionConstants;
import com.enterprise.canteen.common.auth.RequirePermission;
import com.enterprise.canteen.common.result.Result;
import com.enterprise.canteen.dto.nutrition.IngredientNutritionCreateRequest;
import com.enterprise.canteen.dto.nutrition.IngredientNutritionUpdateRequest;
import com.enterprise.canteen.service.IngredientNutritionService;
import com.enterprise.canteen.vo.nutrition.IngredientNutritionVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/dish/ingredients/{ingredientId}/nutrition")
@RequirePermission(PermissionConstants.INGREDIENT_VIEW)
public class IngredientNutritionController {

    private final IngredientNutritionService ingredientNutritionService;

    @PostMapping
    @RequirePermission(PermissionConstants.INGREDIENT_WRITE)
    public Result<Long> create(@PathVariable Long ingredientId, @Valid @RequestBody IngredientNutritionCreateRequest request) {
        return Result.success(ingredientNutritionService.create(ingredientId, request));
    }

    @PutMapping
    @RequirePermission(PermissionConstants.INGREDIENT_WRITE)
    public Result<Void> update(@PathVariable Long ingredientId, @Valid @RequestBody IngredientNutritionUpdateRequest request) {
        ingredientNutritionService.update(ingredientId, request);
        return Result.success();
    }

    @GetMapping
    public Result<IngredientNutritionVO> getByIngredientId(@PathVariable Long ingredientId) {
        return Result.success(ingredientNutritionService.getByIngredientId(ingredientId));
    }
}