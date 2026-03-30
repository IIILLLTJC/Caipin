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
public class CreateDishSaveStrategy implements DishSaveStrategy {

    private static final Long DEFAULT_OPERATOR = 0L;

    private final DishMapper dishMapper;
    private final DishCategoryMapper dishCategoryMapper;
    private final DishSpecMapper dishSpecMapper;

    @Override
    public BusinessProcessType getType() {
        return BusinessProcessType.DISH_CREATE;
    }

    @Override
    public Long process(DishSaveContext context) {
        validateDishCodeUnique(context.getDishCode(), null);
        DishCategory category = validateCategoryExists(context.getCategoryId());
        DishSpec spec = validateSpecExists(context.getSpecId());
        LocalDateTime now = LocalDateTime.now();

        Dish dish = new Dish();
        dish.setDishCode(context.getDishCode());
        dish.setDishName(context.getDishName());
        dish.setCategoryId(category.getId());
        dish.setSpecId(spec.getId());
        dish.setPrice(context.getPrice());
        dish.setDescription(context.getDescription());
        dish.setImageUrl(context.getImageUrl());
        dish.setStatus(context.getStatus());
        dish.setDeleted(0);
        dish.setCreatedBy(DEFAULT_OPERATOR);
        dish.setUpdatedBy(DEFAULT_OPERATOR);
        dish.setCreatedTime(now);
        dish.setUpdatedTime(now);
        dishMapper.insert(dish);
        return dish.getId();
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
        if (existing != null && (currentId == null || !existing.getId().equals(currentId))) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "dishCode already exists");
        }
    }
}