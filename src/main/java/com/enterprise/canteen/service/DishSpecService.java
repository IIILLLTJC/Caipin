package com.enterprise.canteen.service;

import com.enterprise.canteen.dto.spec.DishSpecCreateRequest;
import com.enterprise.canteen.dto.spec.DishSpecPageQuery;
import com.enterprise.canteen.dto.spec.DishSpecUpdateRequest;
import com.enterprise.canteen.vo.common.PageResult;
import com.enterprise.canteen.vo.spec.DishSpecVO;

public interface DishSpecService {

    Long create(DishSpecCreateRequest request);

    void update(Long id, DishSpecUpdateRequest request);

    void delete(Long id);

    DishSpecVO getById(Long id);

    PageResult<DishSpecVO> page(DishSpecPageQuery query);

    void updateStatus(Long id, Integer status);
}