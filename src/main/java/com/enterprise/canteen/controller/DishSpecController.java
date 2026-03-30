package com.enterprise.canteen.controller;

import com.enterprise.canteen.common.auth.PermissionConstants;
import com.enterprise.canteen.common.auth.RequirePermission;
import com.enterprise.canteen.common.result.Result;
import com.enterprise.canteen.dto.common.StatusUpdateRequest;
import com.enterprise.canteen.dto.spec.DishSpecCreateRequest;
import com.enterprise.canteen.dto.spec.DishSpecPageQuery;
import com.enterprise.canteen.dto.spec.DishSpecUpdateRequest;
import com.enterprise.canteen.service.DishSpecService;
import com.enterprise.canteen.vo.common.PageResult;
import com.enterprise.canteen.vo.spec.DishSpecVO;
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
@RequestMapping("/api/dish/specifications")
@RequirePermission(PermissionConstants.DISH_VIEW)
public class DishSpecController {

    private final DishSpecService dishSpecService;

    @PostMapping
    @RequirePermission(PermissionConstants.DISH_WRITE)
    public Result<Long> create(@Valid @RequestBody DishSpecCreateRequest request) {
        return Result.success(dishSpecService.create(request));
    }

    @PutMapping("/{id}")
    @RequirePermission(PermissionConstants.DISH_WRITE)
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody DishSpecUpdateRequest request) {
        dishSpecService.update(id, request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequirePermission(PermissionConstants.DISH_WRITE)
    public Result<Void> delete(@PathVariable Long id) {
        dishSpecService.delete(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<DishSpecVO> getById(@PathVariable Long id) {
        return Result.success(dishSpecService.getById(id));
    }

    @GetMapping
    public Result<PageResult<DishSpecVO>> page(@Valid DishSpecPageQuery query) {
        return Result.success(dishSpecService.page(query));
    }

    @PutMapping("/{id}/status")
    @RequirePermission(PermissionConstants.DISH_WRITE)
    public Result<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
        dishSpecService.updateStatus(id, request.getStatus());
        return Result.success();
    }
}