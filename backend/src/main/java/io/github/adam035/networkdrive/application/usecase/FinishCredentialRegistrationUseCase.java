package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.CredentialResult;
import io.github.adam035.networkdrive.application.dto.FinishCredentialRegistrationCommand;
import io.github.adam035.networkdrive.application.exception.RegistrationException;
import io.github.adam035.networkdrive.application.mapper.CredentialMapper;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.application.service.CredentialRegistrationService;
import io.github.adam035.networkdrive.domain.exception.UserDoesNotExist;
import io.github.adam035.networkdrive.domain.model.Credential;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.CredentialRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static io.github.adam035.networkdrive.application.service.RegistrationPurpose.ADD_CREDENTIAL;

@Component
@RequiredArgsConstructor
@Slf4j
public class FinishCredentialRegistrationUseCase {

    private final AuthUserExtractorPort authUserExtractorPort;

    private final CredentialRegistrationService credentialRegistrationService;

    private final CredentialMapper credentialMapper;

    private final CredentialRepository credentialRepository;

    @Transactional
    public CredentialResult finishCredentialRegistration(FinishCredentialRegistrationCommand command) {
        User user = authUserExtractorPort.extractUser()
                .orElseThrow(UserDoesNotExist::new);

        CredentialRegistrationService.CompletedRegistration completed = credentialRegistrationService.finishRegistration(
                command.jwtToken(), user.getId(), ADD_CREDENTIAL, command.publicKeyCredential()
        );

        if (!belongsToUser(completed, user)) {
            throw new RegistrationException("Registration request does not belong to the current user");
        }

        Credential credential = credentialMapper.mapToCredential(user.getId(), completed.result());
        credentialRepository.findByUserIdForUpdate(user.getId());
        if (credentialRepository.existsByAuthenticatorId(credential.getAuthenticatorId())) {
            throw new RegistrationException("Credential is already registered");
        }

        Credential saved = credentialRepository.save(credential);
        log.info("Registered credential {} for user {}", saved.getId(), user.getId());
        return new CredentialResult(saved.getId(), saved.getCreatedAt());
    }

    private boolean belongsToUser(CredentialRegistrationService.CompletedRegistration completed, User user) {
        return Arrays.equals(
                completed.request().getUser().getId().getBytes(),
                user.getId().getBytes(StandardCharsets.UTF_8)
        );
    }

}
