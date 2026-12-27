package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.AuthTokensResult;
import io.github.adam035.networkdrive.application.dto.StartRegistrationCommand;
import io.github.adam035.networkdrive.application.exception.UnauthorizedException;
import io.github.adam035.networkdrive.application.port.AuthTokenPort;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.application.service.CredentialRegistrationService;
import io.github.adam035.networkdrive.domain.exception.UserAlreadyExistsException;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.service.UserService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static io.github.adam035.networkdrive.application.service.RegistrationPurpose.ACCOUNT_REGISTRATION;
import static io.github.adam035.networkdrive.application.service.RegistrationPurpose.ADD_CREDENTIAL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthenticationUseCasesTest {

    @Test
    void shouldStartAccountRegistrationForAvailableUsername() {
        UserService users = mock(UserService.class);
        CredentialRegistrationService registration = mock(CredentialRegistrationService.class);
        User user = new User();
        user.setUsername("alice");
        when(users.isRegistrationAllowed(user)).thenReturn(true);
        when(registration.startRegistration(user, "alice", ACCOUNT_REGISTRATION)).thenReturn("token");

        var result = new StartRegistrationUseCase(users, registration)
                .startRegistration(new StartRegistrationCommand(user));

        assertEquals("token", result.jwtToken());
        assertNotNull(user.getId());
    }

    @Test
    void shouldRejectRegistrationForExistingUsername() {
        UserService users = mock(UserService.class);
        CredentialRegistrationService registration = mock(CredentialRegistrationService.class);
        User user = new User();
        user.setUsername("alice");

        assertThrows(UserAlreadyExistsException.class,
                () -> new StartRegistrationUseCase(users, registration)
                        .startRegistration(new StartRegistrationCommand(user)));

        verify(registration, never()).startRegistration(user, "alice", ACCOUNT_REGISTRATION);
    }

    @Test
    void shouldStartCredentialRegistrationForCurrentUser() {
        AuthUserExtractorPort extractor = mock(AuthUserExtractorPort.class);
        CredentialRegistrationService registration = mock(CredentialRegistrationService.class);
        User user = new User();
        user.setId("user-1");
        when(extractor.extractUser()).thenReturn(Optional.of(user));
        when(registration.startRegistration(user, "user-1", ADD_CREDENTIAL)).thenReturn("token");

        assertEquals("token", new StartCredentialRegistrationUseCase(extractor, registration)
                .startCredentialRegistration().jwtToken());
    }

    @Test
    void shouldRotateTokensUsingRefreshToken() {
        AuthTokenPort tokens = mock(AuthTokenPort.class);
        AuthTokensResult result = mock(AuthTokensResult.class);
        when(tokens.rotateAuthTokens("refresh")).thenReturn(result);

        assertSame(result, new RotateTokensUseCase(tokens).rotateAuthTokens("refresh"));
    }

    @Test
    void shouldRevokeRefreshTokenOnLogout() {
        AuthTokenPort tokens = mock(AuthTokenPort.class);

        new LogoutUseCase(tokens).logout("refresh");

        verify(tokens).revokeAuthTokens("refresh");
    }

}
