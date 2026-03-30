package com.enterprise.canteen.controller;

import com.enterprise.canteen.common.result.Result;
import com.enterprise.canteen.vo.common.HealthStatusResponse;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class HealthController {

    private final JdbcTemplate jdbcTemplate;
    private final StringRedisTemplate stringRedisTemplate;

    @Value("${spring.application.name}")
    private String applicationName;

    @GetMapping("/health")
    public Result<HealthStatusResponse> health() {
        String dbStatus = "UP";
        String redisStatus = "UP";

        try {
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
        } catch (Exception exception) {
            dbStatus = "DOWN: " + exception.getClass().getSimpleName();
        }

        try {
            String pingResult = stringRedisTemplate.execute((RedisConnection connection) -> connection.ping());
            if (pingResult == null || pingResult.isBlank()) {
                redisStatus = "DOWN";
            }
        } catch (Exception exception) {
            redisStatus = "DOWN: " + exception.getClass().getSimpleName();
        }

        String overallStatus = "UP";
        if (!"UP".equals(dbStatus) || !"UP".equals(redisStatus)) {
            overallStatus = "DEGRADED";
        }

        return Result.success(HealthStatusResponse.builder()
                .applicationName(applicationName)
                .status(overallStatus)
                .dbStatus(dbStatus)
                .redisStatus(redisStatus)
                .serverTime(LocalDateTime.now())
                .build());
    }
}
