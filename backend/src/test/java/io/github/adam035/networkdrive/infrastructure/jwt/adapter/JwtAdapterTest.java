package io.github.adam035.networkdrive.infrastructure.jwt.adapter;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Duration;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtAdapterTest {

    private JwtAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new JwtAdapter(Jwts.SIG.HS256.key().build());
    }

    @ParameterizedTest
    @CsvSource({"user-1, access, true", "user-2, access, false", "user-1, refresh, false"})
    void shouldValidateSubjectAndTokenType(String subject, String tokenType, boolean expected) {
        String token = adapter.generateToken("user-1", Map.of("token_type", "access"), Duration.ofMinutes(5));

        assertEquals(expected, adapter.validateToken(token, subject, tokenType));
    }

    @Test
    void shouldRejectExpiredToken() {
        String token = adapter.generateToken("user-1", Map.of(), Duration.ofSeconds(-1));

        assertThrows(JwtException.class, () -> adapter.validateToken(token));
    }

    @Test
    void shouldReadSignedClaim() {
        String token = adapter.generateToken("user-1", Map.of("sid", "session-1"), Duration.ofMinutes(5));

        assertEquals("session-1", adapter.extractClaim(token, claims -> claims.get("sid", String.class)));
    }

}
