package com.enterprise.canteen.mapper;

import com.enterprise.canteen.entity.DishIngredient;
import com.enterprise.canteen.vo.dishingredient.DishIngredientVO;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface DishIngredientMapper {

    List<DishIngredientVO> selectVOListByDishId(@Param("dishId") Long dishId);

    DishIngredient selectById(@Param("id") Long id);

    List<DishIngredient> selectByDishId(@Param("dishId") Long dishId);

    int insert(DishIngredient dishIngredient);

    int logicalDeleteById(@Param("id") Long id, @Param("updatedBy") Long updatedBy);

    int logicalDeleteByDishId(@Param("dishId") Long dishId, @Param("updatedBy") Long updatedBy);
}