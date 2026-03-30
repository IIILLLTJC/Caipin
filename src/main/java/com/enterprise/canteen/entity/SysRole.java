package com.enterprise.canteen.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class SysRole {

    private Long id;

    private String roleCode;

    private String roleName;

    private Integer status;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;
}