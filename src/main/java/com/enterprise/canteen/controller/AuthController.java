package com.enterprise.canteen.controller;

import com.enterprise.canteen.common.result.Result;
import com.enterprise.canteen.dto.auth.LoginRequest;
import com.enterprise.canteen.service.AuthService;
import com.enterprise.canteen.vo.auth.CurrentUserVO;
import com.enterprise.canteen.vo.auth.LoginResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/auth/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }

    @GetMapping("/auth/me")
    public Result<CurrentUserVO> currentUser() {
        return Result.success(authService.currentUser());
    }
}