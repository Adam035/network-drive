package io.github.adam035.networkdrive.application.usecase;

import com.yubico.webauthn.AssertionRequest;
import io.github.adam035.networkdrive.application.dto.FinishLoginCommand;
import io.github.adam035.networkdrive.application.port.AssertionPort;
import io.github.adam035.networkdrive.application.port.AuthTokenPort;
import io.github.adam035.networkdrive.application.port.JwtPort;
import io.github.adam035.networkdrive.domain.repository.UserRepository;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LoginUseCasesTest {

    @Test
    void shouldIssueShortLivedAssertionRequestToken() throws Exception {
        AssertionPort assertions = mock(AssertionPort.class);
        JwtPort jwt = mock(JwtPort.class);
        AssertionRequest request = mock(AssertionRequest.class);
        when(assertions.startAssertion()).thenReturn(request);
        when(request.toJson()).thenReturn("request-json");
        when(jwt.generateToken("assertion", Map.of("request", "request-json"), Duration.ofMinutes(2)))
                .thenReturn("token");

        assertEquals("token", new StartLoginUseCase(assertions, jwt).startLogin().jwtToken());
    }

    @Test
    void shouldRejectFinishingLoginWithInvalidAssertionToken() {
        AssertionPort assertions = mock(AssertionPort.class);
        JwtPort jwt = mock(JwtPort.class);
        AuthTokenPort tokens = mock(AuthTokenPort.class);
        UserRepository users = mock(UserRepository.class);

        assertThrows(JwtException.class,
                () -> new FinishLoginUseCase(assertions, jwt, tokens, users)
                        .finishLogin(new FinishLoginCommand(null, "invalid")));

        verify(tokens, never()).generateAuthTokens("user-1");
    }

}
