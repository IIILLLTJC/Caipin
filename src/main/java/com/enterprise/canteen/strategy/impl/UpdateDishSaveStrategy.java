package com.enterprise.canteen.strategy.impl;

import com.enterprise.canteen.common.exception.BusinessException;
import com.enterprise.canteen.common.result.ResultCode;
import com.enterprise.canteen.entity.Dish;
import com.enterprise.canteen.entity.DishCategory;
import com.enterprise.canteen.entity.DishSpec;
import com.enterprise.canteen.mapper.DishCategoryMapper;
import com.enterprise.canteen.mapper.DishMapper;
import com.enterprise.canteen.mapper.DishSpecMapper;
import com.enterprise.canteen.strategy.BusinessProcessType;
import com.enterprise.canteen.strategy.DishSaveStrategy;
import com.enterprise.canteen.strategy.context.DishSaveContext;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UpdateDishSaveStrategy implements DishSaveStrategy {

    private static final Long DEFAULT_OPERATOR = 0L;

    private final DishMapper dishMapper;
    private final DishCategoryMapper dishCategoryMapper;
    private final DishSpecMapper dishSpecMapper;

    @Override
    public BusinessProcessType getType() {
        return BusinessProcessType.DISH_UPDATE;
    }

    @Override
    public Long process(DishSaveContext context) {
        Dish existing = getDishEntity(context.getDishId());
        validateDishCodeUnique(context.getDishCode(), context.getDishId());
        DishCategory category = validateCategoryExists(context.getCategoryId());
        DishSpec spec = validateSpecExists(context.getSpecId());

        existing.setDishCode(context.getDishCode());
        existing.setDishName(context.getDishName());
        existing.setCategoryId(category.getId());
        existing.setSpecId(spec.getId());
        existing.setPrice(context.getPrice());
        existing.setDescription(context.getDescription());
        existing.setImageUrl(context.getImageUrl());
        existing.setStatus(context.getStatus());
        existing.setUpdatedBy(DEFAULT_OPERATOR);
        existing.setUpdatedTime(LocalDateTime.now());
        dishMapper.updateById(existing);
        return existing.getId();
    }

    private Dish getDishEntity(Long id) {
        Dish dish = dishMapper.selectById(id);
        if (dish == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "dish not found");
        }
        return dish;
    }

    private DishCategory validateCategoryExists(Long categoryId) {
        DishCategory category = dishCategoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "dish category does not exist");
        }
        return category;
    }

    private DishSpec validateSpecExists(Long specId) {
        DishSpec spec = dishSpecMapper.selectById(specId);
        if (spec == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "dish specification does not exist");
        }
        return spec;
    }

    private void validateDishCodeUnique(String dishCode, Long currentId) {
        Dish existing = dishMapper.selectByDishCode(dishCode);
        if (existing != null && !existing.getId().equals(currentId)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "dishCode already exists");
        }
    }
}