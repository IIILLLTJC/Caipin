package com.enterprise.canteen.service;

import com.enterprise.canteen.common.auth.LoginUser;

public interface TokenService {

    String createToken(LoginUser loginUser);

    LoginUser getLoginUser(String token);

    void removeToken(String token);

    Long getExpiresInSeconds();
}