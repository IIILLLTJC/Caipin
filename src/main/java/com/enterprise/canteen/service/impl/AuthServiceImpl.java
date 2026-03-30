package com.enterprise.canteen.service.impl;

import com.enterprise.canteen.common.auth.LoginUser;
import com.enterprise.canteen.common.auth.LoginUserHolder;
import com.enterprise.canteen.common.exception.BusinessException;
import com.enterprise.canteen.common.result.ResultCode;
import com.enterprise.canteen.dto.auth.LoginRequest;
import com.enterprise.canteen.entity.SysRole;
import com.enterprise.canteen.entity.SysUser;
import com.enterprise.canteen.mapper.SysMenuMapper;
import com.enterprise.canteen.mapper.SysRoleMapper;
import com.enterprise.canteen.mapper.SysUserMapper;
import com.enterprise.canteen.service.AuthService;
import com.enterprise.canteen.service.TokenService;
import com.enterprise.canteen.utils.PasswordUtils;
import com.enterprise.canteen.vo.auth.CurrentUserVO;
import com.enterprise.canteen.vo.auth.LoginResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysMenuMapper sysMenuMapper;
    private final TokenService tokenService;

    @Override
    public LoginResponse login(LoginRequest request) {
        SysUser user = sysUserMapper.selectByUsername(request.getUsername());
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "username or password is incorrect");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "user is disabled");
        }
        if (!PasswordUtils.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "username or password is incorrect");
        }

        List<String> roleCodes = sysRoleMapper.selectByUserId(user.getId()).stream()
                .map(SysRole::getRoleCode)
                .distinct()
                .toList();
        List<String> permissionCodes = sysMenuMapper.selectPermissionCodesByUserId(user.getId()).stream()
                .distinct()
                .toList();

        LoginUser loginUser = LoginUser.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .roleCodes(roleCodes)
                .permissionCodes(permissionCodes)
                .build();
        String token = tokenService.createToken(loginUser);

        return LoginResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .token(token)
                .expiresInSeconds(tokenService.getExpiresInSeconds())
                .roleCodes(roleCodes)
                .permissionCodes(permissionCodes)
                .build();
    }

    @Override
    public CurrentUserVO currentUser() {
        LoginUser loginUser = LoginUserHolder.getRequired();
        return CurrentUserVO.builder()
                .userId(loginUser.getUserId())
                .username(loginUser.getUsername())
                .nickname(loginUser.getNickname())
                .roleCodes(loginUser.getRoleCodes())
                .permissionCodes(loginUser.getPermissionCodes())
                .build();
    }
}