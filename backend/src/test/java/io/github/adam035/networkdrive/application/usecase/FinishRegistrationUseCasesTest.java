package io.github.adam035.networkdrive.application.usecase;

import com.yubico.webauthn.RegistrationResult;
import com.yubico.webauthn.data.ByteArray;
import com.yubico.webauthn.data.PublicKeyCredentialCreationOptions;
import com.yubico.webauthn.data.UserIdentity;
import io.github.adam035.networkdrive.application.dto.FinishCredentialRegistrationCommand;
import io.github.adam035.networkdrive.application.dto.FinishRegistrationCommand;
import io.github.adam035.networkdrive.application.exception.RegistrationException;
import io.github.adam035.networkdrive.application.mapper.CredentialMapper;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.application.service.CredentialRegistrationService;
import io.github.adam035.networkdrive.domain.model.Credential;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.CredentialRepository;
import io.github.adam035.networkdrive.domain.service.UserService;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static io.github.adam035.networkdrive.application.service.RegistrationPurpose.ACCOUNT_REGISTRATION;
import static io.github.adam035.networkdrive.application.service.RegistrationPurpose.ADD_CREDENTIAL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FinishRegistrationUseCasesTest {

    @Test
    void shouldCreateUserFromVerifiedRegistrationRequestId() {
        CredentialRegistrationService registration = mock(CredentialRegistrationService.class);
        CredentialMapper mapper = mock(CredentialMapper.class);
        UserService users = mock(UserService.class);
        User user = new User();
        user.setUsername("alice");
        PublicKeyCredentialCreationOptions request = requestFor("user-1");
        RegistrationResult result = mock(RegistrationResult.class);
        Credential credential = new Credential();
        when(registration.finishRegistration("token", "alice", ACCOUNT_REGISTRATION, null))
                .thenReturn(new CredentialRegistrationService.CompletedRegistration(request, result));
        when(mapper.mapToCredential("user-1", result)).thenReturn(credential);

        var response = new FinishRegistrationUseCase(registration, mapper, users)
                .finishRegistration(new FinishRegistrationCommand(null, "token", user));

        assertEquals("alice has been registered successfully", response.message());
        verify(users).registerUser("user-1", user, credential);
    }

    @Test
    void shouldRejectCredentialRegistrationForAnotherUser() {
        AuthUserExtractorPort extractor = mock(AuthUserExtractorPort.class);
        CredentialRegistrationService registration = mock(CredentialRegistrationService.class);
        CredentialMapper mapper = mock(CredentialMapper.class);
        CredentialRepository repository = mock(CredentialRepository.class);
        User user = new User();
        user.setId("user-1");
        PublicKeyCredentialCreationOptions request = requestFor("other-user");
        RegistrationResult result = mock(RegistrationResult.class);
        when(extractor.extractUser()).thenReturn(Optional.of(user));
        when(registration.finishRegistration("token", "user-1", ADD_CREDENTIAL, null))
                .thenReturn(new CredentialRegistrationService.CompletedRegistration(
                        request, result));

        assertThrows(RegistrationException.class,
                () -> new FinishCredentialRegistrationUseCase(extractor, registration, mapper, repository)
                        .finishCredentialRegistration(new FinishCredentialRegistrationCommand("token", null)));

        verify(repository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    private PublicKeyCredentialCreationOptions requestFor(String id) {
        PublicKeyCredentialCreationOptions request = mock(PublicKeyCredentialCreationOptions.class);
        UserIdentity identity = mock(UserIdentity.class);
        when(identity.getId()).thenReturn(new ByteArray(id.getBytes(StandardCharsets.UTF_8)));
        when(request.getUser()).thenReturn(identity);
        return request;
    }

}
