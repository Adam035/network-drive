package io.github.adam035.networkdrive.application.service;

import io.github.adam035.networkdrive.application.exception.InvalidJwtException;
import io.github.adam035.networkdrive.application.port.AuthSessionRevocationCachePort;
import io.github.adam035.networkdrive.domain.model.AuthSession;
import io.github.adam035.networkdrive.domain.repository.AuthSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.dao.DataAccessResourceFailureException;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthSessionServiceTest {

    private AuthSessionRepository repository;

    private AuthSessionRevocationCachePort cache;

    private AuthSessionService service;

    @BeforeEach
    void setUp() {
        repository = mock(AuthSessionRepository.class);
        cache = mock(AuthSessionRevocationCachePort.class);
        service = new AuthSessionService(repository, cache);
    }

    @ParameterizedTest
    @CsvSource({
            "user-1, false, false, true",
            "user-2, false, false, false",
            "user-1, true, false, false",
            "user-1, false, true, false"
    })
    void shouldCheckSessionActivity(String requestedUserId, boolean revoked, boolean expired, boolean expected) {
        AuthSession session = session(expired);
        if (revoked) {
            session.setRevokedAt(Instant.now());
        }
        when(repository.findById("session-1")).thenReturn(Optional.of(session));

        assertEquals(expected, service.isActive("session-1", requestedUserId));
    }

    @Test
    void shouldRejectSessionRevokedInCacheWithoutQueryingDatabase() {
        when(cache.isRevoked("session-1")).thenReturn(true);

        assertFalse(service.isActive("session-1", "user-1"));

        verify(repository, never()).findById(any());
    }

    @Test
    void shouldCheckDatabaseWhenRevocationCacheFails() {
        when(cache.isRevoked("session-1")).thenThrow(new DataAccessResourceFailureException("unavailable"));
        when(repository.findById("session-1")).thenReturn(Optional.of(session(false)));

        assertTrue(service.isActive("session-1", "user-1"));
    }

    @Test
    void shouldRotateRefreshTokenForActiveSession() {
        AuthSession session = session(false);
        when(repository.findByIdForUpdate("session-1")).thenReturn(Optional.of(session));
        Instant nextExpiry = Instant.now().plusSeconds(7200);

        service.rotateSession("session-1", "user-1", "refresh-1", "refresh-2", nextExpiry);

        assertEquals("refresh-2", session.getRefreshTokenId());
        assertEquals(nextExpiry, session.getExpiresAt());
        verify(repository).save(session);
    }

    @Test
    void shouldRevokeSessionWhenRefreshTokenIsReused() {
        AuthSession session = session(false);
        when(repository.findByIdForUpdate("session-1")).thenReturn(Optional.of(session));

        assertThrows(InvalidJwtException.class, () -> service.rotateSession(
                "session-1", "user-1", "old-refresh", "refresh-2", Instant.now().plusSeconds(7200)
        ));

        assertNotNull(session.getRevokedAt());
        verify(repository).save(session);
        verify(cache).markRevoked("session-1", session.getExpiresAt());
    }

    private AuthSession session(boolean expired) {
        AuthSession session = new AuthSession();
        session.setId("session-1");
        session.setUserId("user-1");
        session.setRefreshTokenId("refresh-1");
        session.setExpiresAt(Instant.now().plusSeconds(expired ? -3600 : 3600));
        return session;
    }

}
