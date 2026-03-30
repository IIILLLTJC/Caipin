package com.enterprise.canteen.mapper;

import com.enterprise.canteen.entity.SysRole;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface SysRoleMapper {

    List<SysRole> selectByUserId(@Param("userId") Long userId);
}