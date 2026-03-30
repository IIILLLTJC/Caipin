package com.enterprise.canteen.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class SysUser {

    private Long id;
    private String username;
    private String password;
    private String nickname;
    private Integer status;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}
