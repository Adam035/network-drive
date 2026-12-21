package io.github.adam035.networkdrive.infrastructure.redis.adapter;

import io.github.adam035.networkdrive.application.port.AuthSessionRevocationCachePort;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Component
@RequiredArgsConstructor
public class RedisAuthSessionRevocationAdapter implements AuthSessionRevocationCachePort {

    private static final String PREFIX = "auth:revoked-session:";

    private final StringRedisTemplate redisTemplate;

    @Override
    public void markRevoked(String sessionId, Instant expiresAt) {
        Duration ttl = Duration.between(Instant.now(), expiresAt);
        if (ttl.compareTo(Duration.ZERO) > 0) {
            redisTemplate.opsForValue().set(PREFIX + sessionId, "1", ttl);
        }
    }

    @Override
    public boolean isRevoked(String sessionId) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(PREFIX + sessionId));
    }

}
