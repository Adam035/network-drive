package io.github.adam035.networkdrive.infrastructure.redis.adapter;

import io.github.adam035.networkdrive.application.dto.OAuth2Attempt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RedisAdaptersTest {

    @ParameterizedTest
    @CsvSource({"3600, true", "-3600, false"})
    void shouldCacheRevocationOnlyUntilSessionExpires(long secondsUntilExpiry, boolean shouldWrite) {
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        @SuppressWarnings("unchecked")
        ValueOperations<String, String> values = mock(ValueOperations.class);
        when(redis.opsForValue()).thenReturn(values);

        new RedisAuthSessionRevocationAdapter(redis).markRevoked(
                "session-1", Instant.now().plusSeconds(secondsUntilExpiry));

        if (shouldWrite) {
            verify(values).set(eq("auth:revoked-session:session-1"), eq("1"), any(Duration.class));
        } else {
            verify(values, never()).set(any(), any(), any(Duration.class));
        }
    }

    @Test
    void shouldReadRevocationStatusFromRedis() {
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        when(redis.hasKey("auth:revoked-session:session-1")).thenReturn(true);

        assertTrue(new RedisAuthSessionRevocationAdapter(redis).isRevoked("session-1"));
    }

    @Test
    void shouldStoreAuthorizationCodeWithTwoMinuteExpiry() {
        @SuppressWarnings("unchecked")
        RedisTemplate<String, OAuth2Attempt> redis = mock(RedisTemplate.class);
        @SuppressWarnings("unchecked")
        ValueOperations<String, OAuth2Attempt> values = mock(ValueOperations.class);
        OAuth2Attempt attempt = mock(OAuth2Attempt.class);
        when(redis.opsForValue()).thenReturn(values);

        new RedisAuthorizationCodeStoreAdapter(redis).put("code-1", attempt);

        verify(values).set("oauth2:code:code-1", attempt, Duration.ofMinutes(2));
    }

}
