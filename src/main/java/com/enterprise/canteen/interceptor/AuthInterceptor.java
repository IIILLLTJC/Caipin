package com.enterprise.canteen.interceptor;

import com.enterprise.canteen.common.auth.LoginUser;
import com.enterprise.canteen.common.auth.LoginUserHolder;
import com.enterprise.canteen.common.auth.RequirePermission;
import com.enterprise.canteen.common.exception.BusinessException;
import com.enterprise.canteen.common.result.ResultCode;
import com.enterprise.canteen.service.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final TokenService tokenService;

    @Value("${app.auth.token-header:X-Token}")
    private String tokenHeader;

    @Value("${app.auth.authorization-prefix:Bearer }")
    private String authorizationPrefix;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        String token = resolveToken(request);
        if (!StringUtils.hasText(token)) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "please login first");
        }

        LoginUser loginUser = tokenService.getLoginUser(token);
        if (loginUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "login status is invalid or expired");
        }
        LoginUserHolder.set(loginUser);

        RequirePermission permission = AnnotatedElementUtils.findMergedAnnotation(handlerMethod.getMethod(), RequirePermission.class);
        if (permission == null) {
            permission = AnnotatedElementUtils.findMergedAnnotation(handlerMethod.getBeanType(), RequirePermission.class);
        }
        if (permission == null || !StringUtils.hasText(permission.value())) {
            return true;
        }

        List<String> permissionCodes = loginUser.getPermissionCodes();
        if (permissionCodes == null || !permissionCodes.contains(permission.value())) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "access denied: missing permission " + permission.value());
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        LoginUserHolder.clear();
    }

    private String resolveToken(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(authorization)) {
            if (authorizationPrefix != null && authorization.startsWith(authorizationPrefix)) {
                return authorization.substring(authorizationPrefix.length()).trim();
            }
            return authorization.trim();
        }
        String customHeaderToken = request.getHeader(tokenHeader);
        if (StringUtils.hasText(customHeaderToken)) {
            return customHeaderToken.trim();
        }
        String parameterToken = request.getParameter("token");
        return StringUtils.hasText(parameterToken) ? parameterToken.trim() : null;
    }
}