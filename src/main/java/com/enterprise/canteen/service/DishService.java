package com.enterprise.canteen.service;

import com.enterprise.canteen.dto.dish.DishCreateRequest;
import com.enterprise.canteen.dto.dish.DishPageQuery;
import com.enterprise.canteen.dto.dish.DishUpdateRequest;
import com.enterprise.canteen.vo.common.PageResult;
import com.enterprise.canteen.vo.dish.DishVO;

public interface DishService {

    Long create(DishCreateRequest request);

    void update(Long id, DishUpdateRequest request);

    void delete(Long id);

    DishVO getById(Long id);

    PageResult<DishVO> page(DishPageQuery query);

    void updateStatus(Long id, Integer status);

    DishVO updateImage(Long id, String imageUrl);
}