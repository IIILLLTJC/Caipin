package com.enterprise.canteen.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class SysMenu {

    private Long id;

    private Long parentId;

    private String menuName;

    private String menuType;

    private String routePath;

    private String permissionCode;

    private Integer sortNo;

    private Integer status;

    private Integer deleted;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;
}