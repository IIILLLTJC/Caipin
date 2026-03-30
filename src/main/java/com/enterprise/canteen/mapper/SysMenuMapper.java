package com.enterprise.canteen.mapper;

import com.enterprise.canteen.entity.SysMenu;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface SysMenuMapper {

    List<SysMenu> selectByUserId(@Param("userId") Long userId);

    List<String> selectPermissionCodesByUserId(@Param("userId") Long userId);
}