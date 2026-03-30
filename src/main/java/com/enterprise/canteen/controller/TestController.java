package com.enterprise.canteen.controller;

import com.enterprise.canteen.common.result.Result;
import com.enterprise.canteen.vo.common.PingResponse;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    @GetMapping("/test/ping")
    public Result<PingResponse> ping() {
        return Result.success(PingResponse.builder()
                .message("pong")
                .profile(activeProfile)
                .serverTime(LocalDateTime.now())
                .build());
    }
}
