package io.github.adam035.networkdrive.infrastructure.jwt.adapter;

import io.github.adam035.networkdrive.application.dto.AuthTokensResult;
import io.github.adam035.networkdrive.application.port.AuthTokenPort;
import io.github.adam035.networkdrive.application.port.JwtPort;
import io.github.adam035.networkdrive.application.service.AuthSessionService;
import io.github.adam035.networkdrive.application.exception.InvalidJwtException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.TemporalAmount;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@AllArgsConstructor
public class JwtAuthTokenAdapter implements AuthTokenPort {

    private static final TemporalAmount ACCESS_TOKEN_TTL = Duration.ofMinutes(5);

    private static final TemporalAmount REFRESH_TOKEN_TTL = Duration.ofDays(1);

    private final JwtPort jwtPort;

    private final AuthSessionService authSessionService;

    @Override
    public AuthTokensResult generateAuthTokens(String userId) {
        String sessionId = UUID.randomUUID().toString();
        String refreshTokenId = UUID.randomUUID().toString();
        AuthTokensResult tokens = createAuthTokens(userId, sessionId, refreshTokenId);
        authSessionService.createSession(sessionId, userId, refreshTokenId, Instant.now().plus(REFRESH_TOKEN_TTL));
        return tokens;
    }

    @Override
    public AuthTokensResult rotateAuthTokens(String refreshToken) {
        if (!jwtPort.validateTokenType(refreshToken, "refresh")) {
            throw new InvalidJwtException();
        }

        String userId = jwtPort.extractClaim(refreshToken, Claims::getSubject);
        String sessionId = jwtPort.extractClaim(refreshToken, claims -> claims.get("sid", String.class));
        String currentRefreshTokenId = jwtPort.extractClaim(refreshToken, Claims::getId);
        if (userId == null || sessionId == null || currentRefreshTokenId == null) {
            throw new InvalidJwtException();
        }
        String nextRefreshTokenId = UUID.randomUUID().toString();
        AuthTokensResult tokens = createAuthTokens(userId, sessionId, nextRefreshTokenId);

        authSessionService.rotateSession(
                sessionId, userId, currentRefreshTokenId, nextRefreshTokenId,
                Instant.now().plus(REFRESH_TOKEN_TTL)
        );
        return tokens;
    }

    @Override
    public void revokeAuthTokens(String refreshToken) {
        if (refreshToken == null) {
            return;
        }

        try {
            if (jwtPort.validateTokenType(refreshToken, "refresh")) {
                String userId = jwtPort.extractClaim(refreshToken, Claims::getSubject);
                String sessionId = jwtPort.extractClaim(refreshToken, claims -> claims.get("sid", String.class));
                authSessionService.revokeSession(sessionId, userId);
            }
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("Ignoring invalid refresh token during logout");
        }
    }

    private AuthTokensResult createAuthTokens(String userId, String sessionId, String refreshTokenId) {
        String accessToken = jwtPort.generateToken(userId, Map.of(
                "token_type", "access", "sid", sessionId, "jti", UUID.randomUUID().toString()
        ), ACCESS_TOKEN_TTL);
        String refreshToken = jwtPort.generateToken(userId, Map.of(
                "token_type", "refresh", "sid", sessionId, "jti", refreshTokenId
        ), REFRESH_TOKEN_TTL);

        return new AuthTokensResult(accessToken, refreshToken);
    }

}
