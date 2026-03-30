package com.enterprise.canteen.controller;

import com.enterprise.canteen.common.auth.PermissionConstants;
import com.enterprise.canteen.common.auth.RequirePermission;
import com.enterprise.canteen.common.result.Result;
import com.enterprise.canteen.dto.common.StatusUpdateRequest;
import com.enterprise.canteen.dto.dish.DishCreateRequest;
import com.enterprise.canteen.dto.dish.DishPageQuery;
import com.enterprise.canteen.dto.dish.DishUpdateRequest;
import com.enterprise.canteen.dto.upload.DishImageBindRequest;
import com.enterprise.canteen.service.DishService;
import com.enterprise.canteen.vo.common.PageResult;
import com.enterprise.canteen.vo.dish.DishVO;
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
@RequestMapping("/api/dish/items")
@RequirePermission(PermissionConstants.DISH_VIEW)
public class DishController {

    private final DishService dishService;

    @PostMapping
    @RequirePermission(PermissionConstants.DISH_WRITE)
    public Result<Long> create(@Valid @RequestBody DishCreateRequest request) {
        return Result.success(dishService.create(request));
    }

    @PutMapping("/{id}")
    @RequirePermission(PermissionConstants.DISH_WRITE)
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody DishUpdateRequest request) {
        dishService.update(id, request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequirePermission(PermissionConstants.DISH_WRITE)
    public Result<Void> delete(@PathVariable Long id) {
        dishService.delete(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<DishVO> getById(@PathVariable Long id) {
        return Result.success(dishService.getById(id));
    }

    @GetMapping
    public Result<PageResult<DishVO>> page(@Valid DishPageQuery query) {
        return Result.success(dishService.page(query));
    }

    @PutMapping("/{id}/status")
    @RequirePermission(PermissionConstants.DISH_WRITE)
    public Result<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
        dishService.updateStatus(id, request.getStatus());
        return Result.success();
    }

    @PutMapping("/{id}/image")
    @RequirePermission(PermissionConstants.DISH_WRITE)
    public Result<DishVO> updateImage(@PathVariable Long id, @Valid @RequestBody DishImageBindRequest request) {
        return Result.success(dishService.updateImage(id, request.getImageUrl()));
    }
}