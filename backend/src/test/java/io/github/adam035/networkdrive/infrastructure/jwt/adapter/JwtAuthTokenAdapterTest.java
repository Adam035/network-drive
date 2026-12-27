package io.github.adam035.networkdrive.infrastructure.jwt.adapter;

import io.github.adam035.networkdrive.application.exception.InvalidJwtException;
import io.github.adam035.networkdrive.application.port.JwtPort;
import io.github.adam035.networkdrive.application.service.AuthSessionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.TemporalAmount;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JwtAuthTokenAdapterTest {

    private JwtPort jwt;

    private AuthSessionService sessions;

    private JwtAuthTokenAdapter adapter;

    @BeforeEach
    void setUp() {
        jwt = mock(JwtPort.class);
        sessions = mock(AuthSessionService.class);
        adapter = new JwtAuthTokenAdapter(jwt, sessions);
    }

    @Test
    void shouldCreateAccessAndRefreshTokensForSameSession() {
        when(jwt.generateToken(eq("user-1"), any(), any())).thenReturn("access", "refresh");

        var result = adapter.generateAuthTokens("user-1");

        assertEquals("access", result.accessToken());
        assertEquals("refresh", result.refreshToken());
        @SuppressWarnings("unchecked")
        ArgumentCaptor<Map<String, Object>> claims = ArgumentCaptor.forClass(Map.class);
        ArgumentCaptor<TemporalAmount> ttl = ArgumentCaptor.forClass(TemporalAmount.class);
        verify(jwt, org.mockito.Mockito.times(2)).generateToken(eq("user-1"), claims.capture(), ttl.capture());
        assertEquals("access", claims.getAllValues().get(0).get("token_type"));
        assertEquals("refresh", claims.getAllValues().get(1).get("token_type"));
        assertEquals(claims.getAllValues().get(0).get("sid"), claims.getAllValues().get(1).get("sid"));
        assertNotEquals(claims.getAllValues().get(0).get("jti"), claims.getAllValues().get(1).get("jti"));
        assertEquals(Duration.ofMinutes(5), ttl.getAllValues().get(0));
        assertEquals(Duration.ofDays(1), ttl.getAllValues().get(1));
        verify(sessions).createSession(eq((String) claims.getAllValues().get(0).get("sid")), eq("user-1"),
                eq((String) claims.getAllValues().get(1).get("jti")), any(Instant.class));
    }

    @Test
    void shouldRejectAccessTokenForRefresh() {
        assertThrows(InvalidJwtException.class, () -> adapter.rotateAuthTokens("access"));

        verify(sessions, never()).rotateSession(any(), any(), any(), any(), any());
    }

    @Test
    void shouldIgnoreNullTokenOnLogout() {
        adapter.revokeAuthTokens(null);

        verify(sessions, never()).revokeSession(any(), any());
    }

}
