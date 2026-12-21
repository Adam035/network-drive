package io.github.adam035.networkdrive.application.service;

import io.github.adam035.networkdrive.application.exception.InvalidJwtException;
import io.github.adam035.networkdrive.application.port.AuthSessionRevocationCachePort;
import io.github.adam035.networkdrive.domain.model.AuthSession;
import io.github.adam035.networkdrive.domain.repository.AuthSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthSessionService {

    private final AuthSessionRepository authSessionRepository;

    private final AuthSessionRevocationCachePort authSessionRevocationCachePort;

    @Transactional
    public void createSession(String sessionId, String userId, String refreshTokenId, Instant expiresAt) {
        AuthSession session = new AuthSession();
        session.setId(sessionId);
        session.setUserId(userId);
        session.setRefreshTokenId(refreshTokenId);
        session.setExpiresAt(expiresAt);
        authSessionRepository.save(session);
    }

    @Transactional(readOnly = true)
    public boolean isActive(String sessionId, String userId) {
        if (sessionId == null || userId == null) {
            return false;
        }

        try {
            if (authSessionRevocationCachePort.isRevoked(sessionId)) {
                return false;
            }
        } catch (DataAccessException e) {
            log.debug("Could not read revocation cache for session {}", sessionId, e);
        }

        Instant now = Instant.now();
        return authSessionRepository.findById(sessionId)
                .filter(session -> Objects.equals(session.getUserId(), userId))
                .filter(session -> session.getRevokedAt() == null)
                .filter(session -> now.isBefore(session.getExpiresAt()))
                .isPresent();
    }

    @Transactional(noRollbackFor = InvalidJwtException.class)
    public void rotateSession(
            String sessionId,
            String userId,
            String currentRefreshTokenId,
            String nextRefreshTokenId,
            Instant nextExpiresAt
    ) {
        if (sessionId == null || userId == null || currentRefreshTokenId == null) {
            throw new InvalidJwtException();
        }

        AuthSession session = authSessionRepository.findByIdForUpdate(sessionId)
                .orElseThrow(InvalidJwtException::new);
        Instant now = Instant.now();

        if (!Objects.equals(session.getUserId(), userId)
                || session.getRevokedAt() != null
                || !now.isBefore(session.getExpiresAt())) {
            throw new InvalidJwtException();
        }

        if (!Objects.equals(session.getRefreshTokenId(), currentRefreshTokenId)) {
            session.setRevokedAt(now);
            authSessionRepository.save(session);
            cacheRevocation(session);
            log.info("Revoked session {} after refresh token reuse", sessionId);
            throw new InvalidJwtException();
        }

        session.setRefreshTokenId(nextRefreshTokenId);
        session.setExpiresAt(nextExpiresAt);
        authSessionRepository.save(session);
    }

    @Transactional
    public void revokeSession(String sessionId, String userId) {
        if (sessionId == null || userId == null) {
            return;
        }

        authSessionRepository.findByIdForUpdate(sessionId)
                .filter(session -> Objects.equals(session.getUserId(), userId))
                .ifPresent(session -> {
                    if (session.getRevokedAt() == null) {
                        session.setRevokedAt(Instant.now());
                        authSessionRepository.save(session);
                        cacheRevocation(session);
                        log.info("Revoked authentication session {} for user {}", sessionId, userId);
                    }
                });
    }

    private void cacheRevocation(AuthSession session) {
        try {
            authSessionRevocationCachePort.markRevoked(session.getId(), session.getExpiresAt());
        } catch (DataAccessException e) {
            log.warn("Could not cache revocation for session {}", session.getId(), e);
        }
    }

}
