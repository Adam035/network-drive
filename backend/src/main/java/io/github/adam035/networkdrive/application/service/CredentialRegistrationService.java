package io.github.adam035.networkdrive.application.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.yubico.webauthn.RegistrationResult;
import com.yubico.webauthn.data.AuthenticatorAttestationResponse;
import com.yubico.webauthn.data.ClientRegistrationExtensionOutputs;
import com.yubico.webauthn.data.PublicKeyCredential;
import com.yubico.webauthn.data.PublicKeyCredentialCreationOptions;
import com.yubico.webauthn.exception.RegistrationFailedException;
import io.github.adam035.networkdrive.application.exception.InvalidJwtException;
import io.github.adam035.networkdrive.application.exception.RegistrationException;
import io.github.adam035.networkdrive.application.port.JwtPort;
import io.github.adam035.networkdrive.application.port.RegistrationPort;
import io.github.adam035.networkdrive.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class CredentialRegistrationService {

    public static final String ACCOUNT_REGISTRATION = "account-registration";

    public static final String ADD_CREDENTIAL = "add-credential";

    private final RegistrationPort registrationPort;

    private final JwtPort jwtPort;

    public String startRegistration(User user, String subject, String purpose) {
        try {
            String request = registrationPort.startRegistration(user).toJson();
            return jwtPort.generateToken(subject, Map.of("request", request, "purpose", purpose), Duration.ofMinutes(2));
        } catch (JsonProcessingException e) {
            throw new RegistrationException("Failed to create registration request");
        }
    }

    public CompletedRegistration finishRegistration(
            String token,
            String subject,
            String purpose,
            PublicKeyCredential<AuthenticatorAttestationResponse, ClientRegistrationExtensionOutputs> credential
    ) {
        if (!jwtPort.validateToken(token, subject)
                || !Objects.equals(purpose, jwtPort.extractClaim(token, claims -> claims.get("purpose", String.class)))) {
            throw new InvalidJwtException();
        }

        try {
            PublicKeyCredentialCreationOptions request = PublicKeyCredentialCreationOptions.fromJson(
                    jwtPort.extractClaim(token, claims -> claims.get("request", String.class))
            );
            RegistrationResult result = registrationPort.finishRegistration(request, credential);
            return new CompletedRegistration(request, result);
        } catch (RegistrationFailedException | JsonProcessingException e) {
            throw new RegistrationException("Failed to finish registration flow");
        }
    }

    public record CompletedRegistration(PublicKeyCredentialCreationOptions request, RegistrationResult result) {
    }

}
