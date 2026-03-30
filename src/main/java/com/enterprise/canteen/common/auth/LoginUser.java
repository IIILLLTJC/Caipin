package com.enterprise.canteen.common.auth;

import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginUser {

    private Long userId;

    private String username;

    private String nickname;

    private List<String> roleCodes;

    private List<String> permissionCodes;
}