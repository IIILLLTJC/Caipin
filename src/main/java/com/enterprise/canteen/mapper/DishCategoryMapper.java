package com.enterprise.canteen.mapper;

import com.enterprise.canteen.dto.category.DishCategoryPageQuery;
import com.enterprise.canteen.entity.DishCategory;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface DishCategoryMapper {

    DishCategory selectById(@Param("id") Long id);

    DishCategory selectByCategoryCode(@Param("categoryCode") String categoryCode);

    Long countByQuery(@Param("query") DishCategoryPageQuery query);

    List<DishCategory> selectPage(@Param("query") DishCategoryPageQuery query);

    int insert(DishCategory dishCategory);

    int updateById(DishCategory dishCategory);

    int updateStatusById(@Param("id") Long id, @Param("status") Integer status, @Param("updatedBy") Long updatedBy);

    int logicalDeleteById(@Param("id") Long id, @Param("updatedBy") Long updatedBy);
}