package com.enterprise.canteen.service;

import com.enterprise.canteen.dto.ingredient.IngredientCreateRequest;
import com.enterprise.canteen.dto.ingredient.IngredientPageQuery;
import com.enterprise.canteen.dto.ingredient.IngredientUpdateRequest;
import com.enterprise.canteen.vo.common.PageResult;
import com.enterprise.canteen.vo.ingredient.IngredientVO;

public interface IngredientService {

    Long create(IngredientCreateRequest request);

    void update(Long id, IngredientUpdateRequest request);

    void delete(Long id);

    IngredientVO getById(Long id);

    PageResult<IngredientVO> page(IngredientPageQuery query);

    void updateStatus(Long id, Integer status);
}