package com.enterprise.canteen.service;

import com.enterprise.canteen.dto.category.DishCategoryCreateRequest;
import com.enterprise.canteen.dto.category.DishCategoryPageQuery;
import com.enterprise.canteen.dto.category.DishCategoryUpdateRequest;
import com.enterprise.canteen.vo.category.DishCategoryVO;
import com.enterprise.canteen.vo.common.PageResult;

public interface DishCategoryService {

    Long create(DishCategoryCreateRequest request);

    void update(Long id, DishCategoryUpdateRequest request);

    void delete(Long id);

    DishCategoryVO getById(Long id);

    PageResult<DishCategoryVO> page(DishCategoryPageQuery query);

    void updateStatus(Long id, Integer status);
}