package io.github.adam035.networkdrive.application.usecase;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.yubico.webauthn.RegistrationResult;
import com.yubico.webauthn.data.PublicKeyCredentialCreationOptions;
import com.yubico.webauthn.exception.RegistrationFailedException;
import io.github.adam035.networkdrive.application.dto.FinishRegistrationCommand;
import io.github.adam035.networkdrive.application.dto.FinishRegistrationResult;
import io.github.adam035.networkdrive.application.dto.KeyPair;
import io.github.adam035.networkdrive.application.exception.InvalidJwtException;
import io.github.adam035.networkdrive.application.exception.RegistrationException;
import io.github.adam035.networkdrive.application.mapper.CredentialMapper;
import io.github.adam035.networkdrive.application.port.EncryptionPort;
import io.github.adam035.networkdrive.application.port.JwtPort;
import io.github.adam035.networkdrive.application.port.KeyGeneratorPort;
import io.github.adam035.networkdrive.application.port.RegistrationPort;
import io.github.adam035.networkdrive.domain.model.Credential;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.service.RecoveryKeyService;
import io.github.adam035.networkdrive.domain.service.UserService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

@Slf4j
@Service
@AllArgsConstructor
public class FinishRegistrationUseCase {

    private final SecureRandom secureRandom;

    private final RegistrationPort registrationPort;

    private final JwtPort jwtPort;

    private final CredentialMapper credentialMapper;

    private final KeyGeneratorPort keyGeneratorPort;

    private final EncryptionPort encryptionPort;

    private final UserService userService;

    private final RecoveryKeyService recoveryKeyService;


    public FinishRegistrationResult finishRegistration(FinishRegistrationCommand finishRegistrationCommand) {
        log.info("Finishing registration");
        String jwtToken = finishRegistrationCommand.jwtToken();
        User user = finishRegistrationCommand.user();

        if (!jwtPort.validateToken(jwtToken, user.getUsername())) {
            throw new InvalidJwtException();
        }

        try {
            PublicKeyCredentialCreationOptions registrationRequest = PublicKeyCredentialCreationOptions.fromJson(
                    jwtPort.extractClaim(jwtToken, claims -> claims.get("request", String.class))
            );

            RegistrationResult registrationResult = registrationPort.finishRegistration(
                    registrationRequest, finishRegistrationCommand.publicKeyCredential()
            );

            User createdUser = createUser(user, registrationRequest, registrationResult);
            String recoveryCodeBase64Url = createRecoveryCode(createdUser);

            return new FinishRegistrationResult(
                    recoveryCodeBase64Url,
                    String.format("%s has been registered successfully", user.getUsername())
            );
        } catch (RegistrationFailedException | JsonProcessingException e) {
            throw new RegistrationException("Failed to finish registration flow");
        }
    }

    private User createUser(
            User user,
            PublicKeyCredentialCreationOptions registrationRequest,
            RegistrationResult registrationResult
    ) {
        String id = new String(registrationRequest.getUser().getId().getBytes(), StandardCharsets.UTF_8);
        Credential credential = credentialMapper.mapToCredential(id, registrationResult);

        return userService.registerUser(id, user, credential);
    }

    private String createRecoveryCode(User user) {
        byte[] recoveryCode = new byte[32];
        byte[] nonce = new byte[12];
        secureRandom.nextBytes(recoveryCode);
        secureRandom.nextBytes(nonce);

        KeyPair keyPair = keyGeneratorPort.generateKeyPair();
        byte[] encryptedPrivateKey = encryptionPort.encrypt(keyPair.privateKey(), recoveryCode, nonce);
        recoveryKeyService.createRecoveryKey(user, keyPair.publicKey(), encryptedPrivateKey, nonce);

        return Base64.getUrlEncoder().encodeToString(recoveryCode);
    }

}
