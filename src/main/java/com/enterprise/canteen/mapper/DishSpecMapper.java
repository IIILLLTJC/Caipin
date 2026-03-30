package com.enterprise.canteen.mapper;

import com.enterprise.canteen.dto.spec.DishSpecPageQuery;
import com.enterprise.canteen.entity.DishSpec;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface DishSpecMapper {

    DishSpec selectById(@Param("id") Long id);

    DishSpec selectBySpecCode(@Param("specCode") String specCode);

    Long countByQuery(@Param("query") DishSpecPageQuery query);

    List<DishSpec> selectPage(@Param("query") DishSpecPageQuery query);

    int insert(DishSpec dishSpec);

    int updateById(DishSpec dishSpec);

    int updateStatusById(@Param("id") Long id, @Param("status") Integer status, @Param("updatedBy") Long updatedBy);

    int logicalDeleteById(@Param("id") Long id, @Param("updatedBy") Long updatedBy);
}