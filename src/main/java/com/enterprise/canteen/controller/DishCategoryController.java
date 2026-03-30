package com.enterprise.canteen.controller;

import com.enterprise.canteen.common.auth.PermissionConstants;
import com.enterprise.canteen.common.auth.RequirePermission;
import com.enterprise.canteen.common.result.Result;
import com.enterprise.canteen.dto.category.DishCategoryCreateRequest;
import com.enterprise.canteen.dto.category.DishCategoryPageQuery;
import com.enterprise.canteen.dto.category.DishCategoryUpdateRequest;
import com.enterprise.canteen.dto.common.StatusUpdateRequest;
import com.enterprise.canteen.service.DishCategoryService;
import com.enterprise.canteen.vo.category.DishCategoryVO;
import com.enterprise.canteen.vo.common.PageResult;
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
@RequestMapping("/api/dish/categories")
@RequirePermission(PermissionConstants.DISH_VIEW)
public class DishCategoryController {

    private final DishCategoryService dishCategoryService;

    @PostMapping
    @RequirePermission(PermissionConstants.DISH_WRITE)
    public Result<Long> create(@Valid @RequestBody DishCategoryCreateRequest request) {
        return Result.success(dishCategoryService.create(request));
    }

    @PutMapping("/{id}")
    @RequirePermission(PermissionConstants.DISH_WRITE)
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody DishCategoryUpdateRequest request) {
        dishCategoryService.update(id, request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequirePermission(PermissionConstants.DISH_WRITE)
    public Result<Void> delete(@PathVariable Long id) {
        dishCategoryService.delete(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<DishCategoryVO> getById(@PathVariable Long id) {
        return Result.success(dishCategoryService.getById(id));
    }

    @GetMapping
    public Result<PageResult<DishCategoryVO>> page(@Valid DishCategoryPageQuery query) {
        return Result.success(dishCategoryService.page(query));
    }

    @PutMapping("/{id}/status")
    @RequirePermission(PermissionConstants.DISH_WRITE)
    public Result<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
        dishCategoryService.updateStatus(id, request.getStatus());
        return Result.success();
    }
}