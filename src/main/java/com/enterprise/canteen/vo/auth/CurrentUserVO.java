package com.enterprise.canteen.vo.auth;

import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CurrentUserVO {

    private Long userId;

    private String username;

    private String nickname;

    private List<String> roleCodes;

    private List<String> permissionCodes;
}