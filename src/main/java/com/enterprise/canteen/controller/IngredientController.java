package com.enterprise.canteen.controller;

import com.enterprise.canteen.common.auth.PermissionConstants;
import com.enterprise.canteen.common.auth.RequirePermission;
import com.enterprise.canteen.common.result.Result;
import com.enterprise.canteen.dto.common.StatusUpdateRequest;
import com.enterprise.canteen.dto.ingredient.IngredientCreateRequest;
import com.enterprise.canteen.dto.ingredient.IngredientPageQuery;
import com.enterprise.canteen.dto.ingredient.IngredientUpdateRequest;
import com.enterprise.canteen.service.IngredientService;
import com.enterprise.canteen.vo.common.PageResult;
import com.enterprise.canteen.vo.ingredient.IngredientVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/dish/ingredients")
@RequirePermission(PermissionConstants.INGREDIENT_VIEW)
public class IngredientController {

    private final IngredientService ingredientService;

    @PostMapping
    @RequirePermission(PermissionConstants.INGREDIENT_WRITE)
    public Result<Long> create(@Valid @RequestBody IngredientCreateRequest request) {
        return Result.success(ingredientService.create(request));
    }

    @PutMapping("/{id}")
    @RequirePermission(PermissionConstants.INGREDIENT_WRITE)
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody IngredientUpdateRequest request) {
        ingredientService.update(id, request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequirePermission(PermissionConstants.INGREDIENT_WRITE)
    public Result<Void> delete(@PathVariable Long id) {
        ingredientService.delete(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<IngredientVO> getById(@PathVariable Long id) {
        return Result.success(ingredientService.getById(id));
    }

    @GetMapping
    public Result<PageResult<IngredientVO>> page(@Valid IngredientPageQuery query) {
        return Result.success(ingredientService.page(query));
    }

    @PutMapping("/{id}/status")
    @RequirePermission(PermissionConstants.INGREDIENT_WRITE)
    public Result<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
        ingredientService.updateStatus(id, request.getStatus());
        return Result.success();
    }
}