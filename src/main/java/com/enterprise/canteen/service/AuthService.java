package com.enterprise.canteen.service;

import com.enterprise.canteen.dto.auth.LoginRequest;
import com.enterprise.canteen.vo.auth.CurrentUserVO;
import com.enterprise.canteen.vo.auth.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    CurrentUserVO currentUser();
}