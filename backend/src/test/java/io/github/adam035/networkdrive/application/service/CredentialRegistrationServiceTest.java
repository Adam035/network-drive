package io.github.adam035.networkdrive.application.service;

import com.yubico.webauthn.data.PublicKeyCredentialCreationOptions;
import io.github.adam035.networkdrive.application.exception.InvalidJwtException;
import io.github.adam035.networkdrive.application.port.JwtPort;
import io.github.adam035.networkdrive.application.port.RegistrationPort;
import io.github.adam035.networkdrive.domain.model.User;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Map;

import static io.github.adam035.networkdrive.application.service.RegistrationPurpose.ADD_CREDENTIAL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CredentialRegistrationServiceTest {

    @Test
    void shouldStartCredentialRegistrationWithPurposeBoundToken() throws Exception {
        RegistrationPort registration = mock(RegistrationPort.class);
        JwtPort jwt = mock(JwtPort.class);
        User user = new User();
        PublicKeyCredentialCreationOptions request = mock(PublicKeyCredentialCreationOptions.class);
        when(registration.startRegistration(user)).thenReturn(request);
        when(request.toJson()).thenReturn("request-json");
        when(jwt.generateToken("user-1", Map.of("request", "request-json",
                "purpose", ADD_CREDENTIAL.getValue()), Duration.ofMinutes(2))).thenReturn("token");

        assertEquals("token", new CredentialRegistrationService(registration, jwt)
                .startRegistration(user, "user-1", ADD_CREDENTIAL));
    }

    @Test
    void shouldRejectFinishingRegistrationWithInvalidToken() {
        RegistrationPort registration = mock(RegistrationPort.class);
        JwtPort jwt = mock(JwtPort.class);

        assertThrows(InvalidJwtException.class,
                () -> new CredentialRegistrationService(registration, jwt)
                        .finishRegistration("invalid", "user-1", ADD_CREDENTIAL, null));
    }

}
