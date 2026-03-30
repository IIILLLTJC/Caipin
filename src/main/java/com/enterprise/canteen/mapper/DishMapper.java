package com.enterprise.canteen.mapper;

import com.enterprise.canteen.dto.dish.DishPageQuery;
import com.enterprise.canteen.entity.Dish;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface DishMapper {

    Dish selectById(@Param("id") Long id);

    Dish selectByDishCode(@Param("dishCode") String dishCode);

    Long countByQuery(@Param("query") DishPageQuery query);

    List<Dish> selectPage(@Param("query") DishPageQuery query);

    int insert(Dish dish);

    int updateById(Dish dish);

    int updateStatusById(@Param("id") Long id, @Param("status") Integer status, @Param("updatedBy") Long updatedBy);

    int updateImageUrlById(@Param("id") Long id, @Param("imageUrl") String imageUrl, @Param("updatedBy") Long updatedBy);

    int logicalDeleteById(@Param("id") Long id, @Param("updatedBy") Long updatedBy);
}