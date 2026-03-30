package com.enterprise.canteen.service.impl;

import com.enterprise.canteen.common.exception.BusinessException;
import com.enterprise.canteen.common.result.ResultCode;
import com.enterprise.canteen.dto.dish.DishCreateRequest;
import com.enterprise.canteen.dto.dish.DishPageQuery;
import com.enterprise.canteen.dto.dish.DishUpdateRequest;
import com.enterprise.canteen.entity.Dish;
import com.enterprise.canteen.entity.DishCategory;
import com.enterprise.canteen.entity.DishSpec;
import com.enterprise.canteen.mapper.DishCategoryMapper;
import com.enterprise.canteen.mapper.DishMapper;
import com.enterprise.canteen.mapper.DishSpecMapper;
import com.enterprise.canteen.service.DishService;
import com.enterprise.canteen.strategy.BusinessProcessType;
import com.enterprise.canteen.strategy.context.DishSaveContext;
import com.enterprise.canteen.strategy.factory.BusinessProcessStrategyFactory;
import com.enterprise.canteen.vo.common.PageResult;
import com.enterprise.canteen.vo.dish.DishVO;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class DishServiceImpl implements DishService {

    private static final Long DEFAULT_OPERATOR = 0L;

    private final DishMapper dishMapper;
    private final DishCategoryMapper dishCategoryMapper;
    private final DishSpecMapper dishSpecMapper;
    private final BusinessProcessStrategyFactory businessProcessStrategyFactory;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(DishCreateRequest request) {
        return businessProcessStrategyFactory.execute(
                BusinessProcessType.DISH_CREATE,
                DishSaveContext.builder()
                        .dishCode(request.getDishCode())
                        .dishName(request.getDishName())
                        .categoryId(request.getCategoryId())
                        .specId(request.getSpecId())
                        .price(request.getPrice())
                        .description(request.getDescription())
                        .imageUrl(request.getImageUrl())
                        .status(request.getStatus())
                        .build());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, DishUpdateRequest request) {
        businessProcessStrategyFactory.execute(
                BusinessProcessType.DISH_UPDATE,
                DishSaveContext.builder()
                        .dishId(id)
                        .dishCode(request.getDishCode())
                        .dishName(request.getDishName())
                        .categoryId(request.getCategoryId())
                        .specId(request.getSpecId())
                        .price(request.getPrice())
                        .description(request.getDescription())
                        .imageUrl(request.getImageUrl())
                        .status(request.getStatus())
                        .build());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        getDishEntity(id);
        dishMapper.logicalDeleteById(id, DEFAULT_OPERATOR);
    }

    @Override
    public DishVO getById(Long id) {
        return toVO(getDishEntity(id));
    }

    @Override
    public PageResult<DishVO> page(DishPageQuery query) {
        Long total = dishMapper.countByQuery(query);
        if (total == null || total == 0L) {
            return PageResult.empty(query.getPageNum(), query.getPageSize());
        }

        List<DishVO> records = dishMapper.selectPage(query)
                .stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        return new PageResult<>(total, query.getPageNum(), query.getPageSize(), records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        getDishEntity(id);
        dishMapper.updateStatusById(id, status, DEFAULT_OPERATOR);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DishVO updateImage(Long id, String imageUrl) {
        if (!StringUtils.hasText(imageUrl)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "imageUrl cannot be blank");
        }
        getDishEntity(id);
        dishMapper.updateImageUrlById(id, imageUrl, DEFAULT_OPERATOR);
        return getById(id);
    }

    private Dish getDishEntity(Long id) {
        Dish dish = dishMapper.selectById(id);
        if (dish == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "dish not found");
        }
        return dish;
    }

    private DishVO toVO(Dish dish) {
        DishCategory category = dishCategoryMapper.selectById(dish.getCategoryId());
        DishSpec spec = dishSpecMapper.selectById(dish.getSpecId());
        return DishVO.builder()
                .id(dish.getId())
                .dishCode(dish.getDishCode())
                .dishName(dish.getDishName())
                .categoryId(dish.getCategoryId())
                .categoryName(category == null ? null : category.getCategoryName())
                .specId(dish.getSpecId())
                .specName(spec == null ? null : spec.getSpecName())
                .price(dish.getPrice())
                .description(dish.getDescription())
                .imageUrl(dish.getImageUrl())
                .status(dish.getStatus())
                .createdBy(dish.getCreatedBy())
                .updatedBy(dish.getUpdatedBy())
                .createdTime(dish.getCreatedTime())
                .updatedTime(dish.getUpdatedTime())
                .build();
    }
}