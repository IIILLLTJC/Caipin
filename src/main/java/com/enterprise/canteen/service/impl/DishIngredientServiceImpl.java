package com.enterprise.canteen.service.impl;

import com.enterprise.canteen.common.exception.BusinessException;
import com.enterprise.canteen.common.result.ResultCode;
import com.enterprise.canteen.dto.dishingredient.DishIngredientItemRequest;
import com.enterprise.canteen.dto.dishingredient.DishIngredientSaveRequest;
import com.enterprise.canteen.entity.Dish;
import com.enterprise.canteen.entity.DishIngredient;
import com.enterprise.canteen.entity.Ingredient;
import com.enterprise.canteen.mapper.DishIngredientMapper;
import com.enterprise.canteen.mapper.DishMapper;
import com.enterprise.canteen.mapper.IngredientMapper;
import com.enterprise.canteen.service.DishIngredientService;
import com.enterprise.canteen.vo.dishingredient.DishIngredientVO;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DishIngredientServiceImpl implements DishIngredientService {

    private static final Long DEFAULT_OPERATOR = 0L;

    private final DishIngredientMapper dishIngredientMapper;
    private final DishMapper dishMapper;
    private final IngredientMapper ingredientMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveForDish(Long dishId, DishIngredientSaveRequest request) {
        validateDishExists(dishId);
        validateIngredientItems(request.getIngredientConfigs());
        dishIngredientMapper.logicalDeleteByDishId(dishId, DEFAULT_OPERATOR);
        LocalDateTime now = LocalDateTime.now();

        for (DishIngredientItemRequest item : request.getIngredientConfigs()) {
            DishIngredient dishIngredient = new DishIngredient();
            dishIngredient.setDishId(dishId);
            dishIngredient.setIngredientId(item.getIngredientId());
            dishIngredient.setWeight(item.getWeight());
            dishIngredient.setUnit(item.getUnit());
            dishIngredient.setRemark(item.getRemark());
            dishIngredient.setDeleted(0);
            dishIngredient.setCreatedBy(DEFAULT_OPERATOR);
            dishIngredient.setUpdatedBy(DEFAULT_OPERATOR);
            dishIngredient.setCreatedTime(now);
            dishIngredient.setUpdatedTime(now);
            dishIngredientMapper.insert(dishIngredient);
        }
    }

    @Override
    public List<DishIngredientVO> listByDishId(Long dishId) {
        validateDishExists(dishId);
        return dishIngredientMapper.selectVOListByDishId(dishId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteConfigItem(Long dishId, Long id) {
        validateDishExists(dishId);
        DishIngredient dishIngredient = dishIngredientMapper.selectById(id);
        if (dishIngredient == null || !dishId.equals(dishIngredient.getDishId())) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "dish ingredient config not found");
        }
        dishIngredientMapper.logicalDeleteById(id, DEFAULT_OPERATOR);
    }

    private Dish validateDishExists(Long dishId) {
        Dish dish = dishMapper.selectById(dishId);
        if (dish == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "dish does not exist");
        }
        return dish;
    }

    private void validateIngredientItems(List<DishIngredientItemRequest> items) {
        Set<Long> ingredientIds = new HashSet<>();
        for (DishIngredientItemRequest item : items) {
            Ingredient ingredient = ingredientMapper.selectById(item.getIngredientId());
            if (ingredient == null) {
                throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "ingredient does not exist");
            }
            if (!ingredientIds.add(item.getIngredientId())) {
                throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "ingredientId duplicated in one dish config request");
            }
        }
    }
}