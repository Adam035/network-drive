package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.AuthTokensResult;
import io.github.adam035.networkdrive.application.dto.ExchangeCodeCommand;
import io.github.adam035.networkdrive.application.dto.OAuth2Attempt;
import io.github.adam035.networkdrive.application.exception.AuthorizationException;
import io.github.adam035.networkdrive.application.port.AuthTokenPort;
import io.github.adam035.networkdrive.application.port.AuthorizationCodeStorePort;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DesktopAuthorizationUseCasesTest {

    @Test
    void shouldExchangeCodeWhenPkceVerifierMatches() throws NoSuchAlgorithmException {
        AuthorizationCodeStorePort store = mock(AuthorizationCodeStorePort.class);
        AuthTokenPort tokens = mock(AuthTokenPort.class);
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        String challenge = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(digest.digest("verifier".getBytes(StandardCharsets.UTF_8)));
        OAuth2Attempt attempt = mock(OAuth2Attempt.class);
        when(attempt.codeChallenge()).thenReturn(challenge);
        when(attempt.userId()).thenReturn("user-1");
        when(store.get("code-1")).thenReturn(Optional.of(attempt));
        AuthTokensResult expected = mock(AuthTokensResult.class);
        when(tokens.generateAuthTokens("user-1")).thenReturn(expected);

        assertSame(expected, new ExchangeCodeUseCode(store, digest, tokens)
                .exchangeCode(new ExchangeCodeCommand("code-1", "verifier")));
    }

    @Test
    void shouldRejectExchangeWhenPkceVerifierDoesNotMatch() throws NoSuchAlgorithmException {
        AuthorizationCodeStorePort store = mock(AuthorizationCodeStorePort.class);
        AuthTokenPort tokens = mock(AuthTokenPort.class);
        OAuth2Attempt attempt = mock(OAuth2Attempt.class);
        when(attempt.codeChallenge()).thenReturn("different");
        when(store.get("code-1")).thenReturn(Optional.of(attempt));

        assertThrows(AuthorizationException.class,
                () -> new ExchangeCodeUseCode(store, MessageDigest.getInstance("SHA-256"), tokens)
                        .exchangeCode(new ExchangeCodeCommand("code-1", "verifier")));

        verify(tokens, never()).generateAuthTokens("user-1");
    }

}
