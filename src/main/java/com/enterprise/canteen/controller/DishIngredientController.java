package com.enterprise.canteen.controller;

import com.enterprise.canteen.common.auth.PermissionConstants;
import com.enterprise.canteen.common.auth.RequirePermission;
import com.enterprise.canteen.common.result.Result;
import com.enterprise.canteen.dto.dishingredient.DishIngredientSaveRequest;
import com.enterprise.canteen.service.DishIngredientService;
import com.enterprise.canteen.vo.dishingredient.DishIngredientVO;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/dish/items/{dishId}/ingredients")
@RequirePermission(PermissionConstants.DISH_VIEW)
public class DishIngredientController {

    private final DishIngredientService dishIngredientService;

    @PutMapping
    @RequirePermission(PermissionConstants.DISH_WRITE)
    public Result<Void> saveForDish(@PathVariable Long dishId, @Valid @RequestBody DishIngredientSaveRequest request) {
        dishIngredientService.saveForDish(dishId, request);
        return Result.success();
    }

    @GetMapping
    public Result<List<DishIngredientVO>> listByDishId(@PathVariable Long dishId) {
        return Result.success(dishIngredientService.listByDishId(dishId));
    }

    @DeleteMapping("/{id}")
    @RequirePermission(PermissionConstants.DISH_WRITE)
    public Result<Void> deleteConfigItem(@PathVariable Long dishId, @PathVariable Long id) {
        dishIngredientService.deleteConfigItem(dishId, id);
        return Result.success();
    }
}