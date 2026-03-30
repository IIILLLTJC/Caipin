package com.enterprise.canteen.service.impl;

import com.enterprise.canteen.common.auth.LoginUser;
import com.enterprise.canteen.service.TokenService;
import com.enterprise.canteen.utils.UuidUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TokenServiceImpl implements TokenService {

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    private final Map<String, LocalTokenRecord> localTokenStore = new ConcurrentHashMap<>();

    @Value("${app.auth.token-prefix}")
    private String tokenPrefix;

    @Value("${app.auth.token-expire-hours}")
    private Long tokenExpireHours;

    @Override
    public String createToken(LoginUser loginUser) {
        String token = UuidUtils.randomToken();
        String serialized = serialize(loginUser);
        long expiresInMillis = Duration.ofHours(tokenExpireHours).toMillis();
        localTokenStore.put(token, new LocalTokenRecord(loginUser, System.currentTimeMillis() + expiresInMillis));
        try {
            stringRedisTemplate.opsForValue().set(tokenPrefix + token, serialized, Duration.ofHours(tokenExpireHours));
        } catch (Exception exception) {
            log.warn("Redis is unavailable, token stored in local fallback cache", exception);
        }
        return token;
    }

    @Override
    public LoginUser getLoginUser(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        try {
            String serialized = stringRedisTemplate.opsForValue().get(tokenPrefix + token);
            if (serialized != null && !serialized.isBlank()) {
                return objectMapper.readValue(serialized, LoginUser.class);
            }
        } catch (Exception exception) {
            log.warn("Redis read failed, fallback to local token cache", exception);
        }
        LocalTokenRecord record = localTokenStore.get(token);
        if (record == null) {
            return null;
        }
        if (record.expireAt() < System.currentTimeMillis()) {
            localTokenStore.remove(token);
            return null;
        }
        return record.loginUser();
    }

    @Override
    public void removeToken(String token) {
        if (token == null || token.isBlank()) {
            return;
        }
        localTokenStore.remove(token);
        try {
            stringRedisTemplate.delete(tokenPrefix + token);
        } catch (Exception exception) {
            log.warn("Redis delete failed, local token cache already cleared", exception);
        }
    }

    @Override
    public Long getExpiresInSeconds() {
        return tokenExpireHours * 3600;
    }

    private String serialize(LoginUser loginUser) {
        try {
            return objectMapper.writeValueAsString(loginUser);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("failed to serialize login user", exception);
        }
    }

    private record LocalTokenRecord(LoginUser loginUser, long expireAt) {
    }
}