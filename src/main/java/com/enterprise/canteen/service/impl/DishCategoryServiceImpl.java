package com.enterprise.canteen.service.impl;

import com.enterprise.canteen.common.exception.BusinessException;
import com.enterprise.canteen.common.result.ResultCode;
import com.enterprise.canteen.dto.category.DishCategoryCreateRequest;
import com.enterprise.canteen.dto.category.DishCategoryPageQuery;
import com.enterprise.canteen.dto.category.DishCategoryUpdateRequest;
import com.enterprise.canteen.entity.DishCategory;
import com.enterprise.canteen.mapper.DishCategoryMapper;
import com.enterprise.canteen.service.DishCategoryService;
import com.enterprise.canteen.vo.category.DishCategoryVO;
import com.enterprise.canteen.vo.common.PageResult;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DishCategoryServiceImpl implements DishCategoryService {

    private static final Long DEFAULT_OPERATOR = 0L;

    private final DishCategoryMapper dishCategoryMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(DishCategoryCreateRequest request) {
        validateCategoryCodeUnique(request.getCategoryCode(), null);
        LocalDateTime now = LocalDateTime.now();

        DishCategory dishCategory = new DishCategory();
        dishCategory.setCategoryCode(request.getCategoryCode());
        dishCategory.setCategoryName(request.getCategoryName());
        dishCategory.setSortNo(request.getSortNo());
        dishCategory.setStatus(request.getStatus());
        dishCategory.setRemark(request.getRemark());
        dishCategory.setCreatedBy(DEFAULT_OPERATOR);
        dishCategory.setCreatedTime(now);
        dishCategory.setUpdatedBy(DEFAULT_OPERATOR);
        dishCategory.setUpdatedTime(now);
        dishCategory.setDeleted(0);
        dishCategoryMapper.insert(dishCategory);
        return dishCategory.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, DishCategoryUpdateRequest request) {
        DishCategory existing = getCategoryEntity(id);
        validateCategoryCodeUnique(request.getCategoryCode(), id);

        existing.setCategoryCode(request.getCategoryCode());
        existing.setCategoryName(request.getCategoryName());
        existing.setSortNo(request.getSortNo());
        existing.setStatus(request.getStatus());
        existing.setRemark(request.getRemark());
        existing.setUpdatedBy(DEFAULT_OPERATOR);
        existing.setUpdatedTime(LocalDateTime.now());

        dishCategoryMapper.updateById(existing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        getCategoryEntity(id);
        dishCategoryMapper.logicalDeleteById(id, DEFAULT_OPERATOR);
    }

    @Override
    public DishCategoryVO getById(Long id) {
        return toVO(getCategoryEntity(id));
    }

    @Override
    public PageResult<DishCategoryVO> page(DishCategoryPageQuery query) {
        Long total = dishCategoryMapper.countByQuery(query);
        if (total == null || total == 0L) {
            return PageResult.empty(query.getPageNum(), query.getPageSize());
        }

        List<DishCategoryVO> records = dishCategoryMapper.selectPage(query)
                .stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        return new PageResult<>(total, query.getPageNum(), query.getPageSize(), records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        getCategoryEntity(id);
        dishCategoryMapper.updateStatusById(id, status, DEFAULT_OPERATOR);
    }

    private DishCategory getCategoryEntity(Long id) {
        DishCategory dishCategory = dishCategoryMapper.selectById(id);
        if (dishCategory == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "dish category not found");
        }
        return dishCategory;
    }

    private void validateCategoryCodeUnique(String categoryCode, Long currentId) {
        DishCategory existing = dishCategoryMapper.selectByCategoryCode(categoryCode);
        if (existing != null && (currentId == null || !existing.getId().equals(currentId))) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "categoryCode already exists");
        }
    }

    private DishCategoryVO toVO(DishCategory dishCategory) {
        return DishCategoryVO.builder()
                .id(dishCategory.getId())
                .categoryCode(dishCategory.getCategoryCode())
                .categoryName(dishCategory.getCategoryName())
                .sortNo(dishCategory.getSortNo())
                .status(dishCategory.getStatus())
                .remark(dishCategory.getRemark())
                .createdBy(dishCategory.getCreatedBy())
                .createdTime(dishCategory.getCreatedTime())
                .updatedBy(dishCategory.getUpdatedBy())
                .updatedTime(dishCategory.getUpdatedTime())
                .build();
    }
}