package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.OAuth2Attempt;
import io.github.adam035.networkdrive.application.dto.OAuth2Command;
import io.github.adam035.networkdrive.application.exception.AuthorizationException;
import io.github.adam035.networkdrive.application.mapper.OAuth2AttemptMapper;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.application.port.AuthorizationCodeStorePort;
import io.github.adam035.networkdrive.domain.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.security.SecureRandom;
import java.util.Optional;

import static io.github.adam035.networkdrive.application.enumerate.CodeChallengeMethod.S256;
import static io.github.adam035.networkdrive.application.enumerate.ResponseType.CODE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthorizeDesktopUseCaseTest {

    private AuthUserExtractorPort extractor;

    private OAuth2AttemptMapper mapper;

    private AuthorizationCodeStorePort store;

    private AuthorizeDesktopUseCase useCase;

    @BeforeEach
    void setUp() {
        extractor = mock(AuthUserExtractorPort.class);
        mapper = mock(OAuth2AttemptMapper.class);
        store = mock(AuthorizationCodeStorePort.class);
        useCase = new AuthorizeDesktopUseCase(new SecureRandom(), extractor, mapper, store);
    }

    @ParameterizedTest
    @CsvSource({
            "browser, CODE, S256",
            "desktop, TOKEN, S256",
            "desktop, CODE, PLAIN"
    })
    void shouldRejectUnsupportedDesktopAuthorizationParameters(String clientId, String responseType,
                                                               String challengeMethod) {
        OAuth2Command command = new OAuth2Command(clientId, "callback",
                io.github.adam035.networkdrive.application.enumerate.ResponseType.valueOf(responseType),
                "challenge",
                io.github.adam035.networkdrive.application.enumerate.CodeChallengeMethod.valueOf(challengeMethod));

        assertThrows(AuthorizationException.class, () -> useCase.authorizeDesktop(command));

        verify(store, never()).put(any(), any());
    }

    @Test
    void shouldStoreAuthorizationAttemptForAuthenticatedUser() {
        User user = new User();
        user.setId("user-1");
        OAuth2Command command = new OAuth2Command("desktop", "callback", CODE, "challenge", S256);
        OAuth2Attempt attempt = mock(OAuth2Attempt.class);
        when(extractor.extractUser()).thenReturn(Optional.of(user));
        when(mapper.mapToOAuth2Attempt(command, "user-1")).thenReturn(attempt);

        var result = useCase.authorizeDesktop(command);

        assertEquals(43, result.code().length());
        verify(store).put(result.code(), attempt);
    }

}
