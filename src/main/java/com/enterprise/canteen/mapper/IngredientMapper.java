package com.enterprise.canteen.mapper;

import com.enterprise.canteen.dto.ingredient.IngredientPageQuery;
import com.enterprise.canteen.entity.Ingredient;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface IngredientMapper {

    Ingredient selectById(@Param("id") Long id);

    Ingredient selectByIngredientCode(@Param("ingredientCode") String ingredientCode);

    Long countByQuery(@Param("query") IngredientPageQuery query);

    List<Ingredient> selectPage(@Param("query") IngredientPageQuery query);

    int insert(Ingredient ingredient);

    int updateById(Ingredient ingredient);

    int updateStatusById(@Param("id") Long id, @Param("status") Integer status, @Param("updatedBy") Long updatedBy);

    int logicalDeleteById(@Param("id") Long id, @Param("updatedBy") Long updatedBy);
}