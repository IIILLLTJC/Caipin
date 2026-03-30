package com.enterprise.canteen.service.impl;

import com.enterprise.canteen.common.exception.BusinessException;
import com.enterprise.canteen.common.result.ResultCode;
import com.enterprise.canteen.dto.spec.DishSpecCreateRequest;
import com.enterprise.canteen.dto.spec.DishSpecPageQuery;
import com.enterprise.canteen.dto.spec.DishSpecUpdateRequest;
import com.enterprise.canteen.entity.DishSpec;
import com.enterprise.canteen.mapper.DishSpecMapper;
import com.enterprise.canteen.service.DishSpecService;
import com.enterprise.canteen.vo.common.PageResult;
import com.enterprise.canteen.vo.spec.DishSpecVO;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DishSpecServiceImpl implements DishSpecService {

    private static final Long DEFAULT_OPERATOR = 0L;

    private final DishSpecMapper dishSpecMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(DishSpecCreateRequest request) {
        validateSpecCodeUnique(request.getSpecCode(), null);
        LocalDateTime now = LocalDateTime.now();

        DishSpec dishSpec = new DishSpec();
        dishSpec.setSpecCode(request.getSpecCode());
        dishSpec.setSpecName(request.getSpecName());
        dishSpec.setPortionWeight(request.getPortionWeight());
        dishSpec.setSortNo(request.getSortNo());
        dishSpec.setStatus(request.getStatus());
        dishSpec.setRemark(request.getRemark());
        dishSpec.setCreatedBy(DEFAULT_OPERATOR);
        dishSpec.setCreatedTime(now);
        dishSpec.setUpdatedBy(DEFAULT_OPERATOR);
        dishSpec.setUpdatedTime(now);
        dishSpec.setDeleted(0);
        dishSpecMapper.insert(dishSpec);
        return dishSpec.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, DishSpecUpdateRequest request) {
        DishSpec existing = getSpecEntity(id);
        validateSpecCodeUnique(request.getSpecCode(), id);

        existing.setSpecCode(request.getSpecCode());
        existing.setSpecName(request.getSpecName());
        existing.setPortionWeight(request.getPortionWeight());
        existing.setSortNo(request.getSortNo());
        existing.setStatus(request.getStatus());
        existing.setRemark(request.getRemark());
        existing.setUpdatedBy(DEFAULT_OPERATOR);
        existing.setUpdatedTime(LocalDateTime.now());

        dishSpecMapper.updateById(existing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        getSpecEntity(id);
        dishSpecMapper.logicalDeleteById(id, DEFAULT_OPERATOR);
    }

    @Override
    public DishSpecVO getById(Long id) {
        return toVO(getSpecEntity(id));
    }

    @Override
    public PageResult<DishSpecVO> page(DishSpecPageQuery query) {
        Long total = dishSpecMapper.countByQuery(query);
        if (total == null || total == 0L) {
            return PageResult.empty(query.getPageNum(), query.getPageSize());
        }

        List<DishSpecVO> records = dishSpecMapper.selectPage(query)
                .stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        return new PageResult<>(total, query.getPageNum(), query.getPageSize(), records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        getSpecEntity(id);
        dishSpecMapper.updateStatusById(id, status, DEFAULT_OPERATOR);
    }

    private DishSpec getSpecEntity(Long id) {
        DishSpec dishSpec = dishSpecMapper.selectById(id);
        if (dishSpec == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "dish specification not found");
        }
        return dishSpec;
    }

    private void validateSpecCodeUnique(String specCode, Long currentId) {
        DishSpec existing = dishSpecMapper.selectBySpecCode(specCode);
        if (existing != null && (currentId == null || !existing.getId().equals(currentId))) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "specCode already exists");
        }
    }

    private DishSpecVO toVO(DishSpec dishSpec) {
        return DishSpecVO.builder()
                .id(dishSpec.getId())
                .specCode(dishSpec.getSpecCode())
                .specName(dishSpec.getSpecName())
                .portionWeight(dishSpec.getPortionWeight())
                .sortNo(dishSpec.getSortNo())
                .status(dishSpec.getStatus())
                .remark(dishSpec.getRemark())
                .createdBy(dishSpec.getCreatedBy())
                .createdTime(dishSpec.getCreatedTime())
                .updatedBy(dishSpec.getUpdatedBy())
                .updatedTime(dishSpec.getUpdatedTime())
                .build();
    }
}