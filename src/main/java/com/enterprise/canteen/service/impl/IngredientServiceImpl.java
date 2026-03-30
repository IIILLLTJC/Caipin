package com.enterprise.canteen.service.impl;

import com.enterprise.canteen.common.exception.BusinessException;
import com.enterprise.canteen.common.result.ResultCode;
import com.enterprise.canteen.dto.ingredient.IngredientCreateRequest;
import com.enterprise.canteen.dto.ingredient.IngredientPageQuery;
import com.enterprise.canteen.dto.ingredient.IngredientUpdateRequest;
import com.enterprise.canteen.entity.Ingredient;
import com.enterprise.canteen.mapper.IngredientMapper;
import com.enterprise.canteen.service.IngredientService;
import com.enterprise.canteen.vo.common.PageResult;
import com.enterprise.canteen.vo.ingredient.IngredientVO;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class IngredientServiceImpl implements IngredientService {

    private static final Long DEFAULT_OPERATOR = 0L;

    private final IngredientMapper ingredientMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(IngredientCreateRequest request) {
        validateIngredientCodeUnique(request.getIngredientCode(), null);
        LocalDateTime now = LocalDateTime.now();

        Ingredient ingredient = new Ingredient();
        ingredient.setIngredientCode(request.getIngredientCode());
        ingredient.setIngredientName(request.getIngredientName());
        ingredient.setUnit(request.getUnit());
        ingredient.setStatus(request.getStatus());
        ingredient.setDeleted(0);
        ingredient.setCreatedBy(DEFAULT_OPERATOR);
        ingredient.setUpdatedBy(DEFAULT_OPERATOR);
        ingredient.setCreatedTime(now);
        ingredient.setUpdatedTime(now);
        ingredientMapper.insert(ingredient);
        return ingredient.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, IngredientUpdateRequest request) {
        Ingredient existing = getIngredientEntity(id);
        validateIngredientCodeUnique(request.getIngredientCode(), id);
        existing.setIngredientCode(request.getIngredientCode());
        existing.setIngredientName(request.getIngredientName());
        existing.setUnit(request.getUnit());
        existing.setStatus(request.getStatus());
        existing.setUpdatedBy(DEFAULT_OPERATOR);
        existing.setUpdatedTime(LocalDateTime.now());
        ingredientMapper.updateById(existing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        getIngredientEntity(id);
        ingredientMapper.logicalDeleteById(id, DEFAULT_OPERATOR);
    }

    @Override
    public IngredientVO getById(Long id) {
        return toVO(getIngredientEntity(id));
    }

    @Override
    public PageResult<IngredientVO> page(IngredientPageQuery query) {
        Long total = ingredientMapper.countByQuery(query);
        if (total == null || total == 0L) {
            return PageResult.empty(query.getPageNum(), query.getPageSize());
        }
        List<IngredientVO> records = ingredientMapper.selectPage(query)
                .stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        return new PageResult<>(total, query.getPageNum(), query.getPageSize(), records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        getIngredientEntity(id);
        ingredientMapper.updateStatusById(id, status, DEFAULT_OPERATOR);
    }

    private Ingredient getIngredientEntity(Long id) {
        Ingredient ingredient = ingredientMapper.selectById(id);
        if (ingredient == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "ingredient not found");
        }
        return ingredient;
    }

    private void validateIngredientCodeUnique(String ingredientCode, Long currentId) {
        Ingredient existing = ingredientMapper.selectByIngredientCode(ingredientCode);
        if (existing != null && (currentId == null || !existing.getId().equals(currentId))) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "ingredientCode already exists");
        }
    }

    private IngredientVO toVO(Ingredient ingredient) {
        return IngredientVO.builder()
                .id(ingredient.getId())
                .ingredientCode(ingredient.getIngredientCode())
                .ingredientName(ingredient.getIngredientName())
                .unit(ingredient.getUnit())
                .status(ingredient.getStatus())
                .createdBy(ingredient.getCreatedBy())
                .updatedBy(ingredient.getUpdatedBy())
                .createdTime(ingredient.getCreatedTime())
                .updatedTime(ingredient.getUpdatedTime())
                .build();
    }
}