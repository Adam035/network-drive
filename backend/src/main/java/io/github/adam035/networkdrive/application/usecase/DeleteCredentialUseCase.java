package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.exception.CannotDeleteLastCredentialException;
import io.github.adam035.networkdrive.application.exception.CredentialNotFoundException;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.domain.exception.UserDoesNotExist;
import io.github.adam035.networkdrive.domain.model.Credential;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.CredentialRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

@Component
@RequiredArgsConstructor
@Slf4j
public class DeleteCredentialUseCase {

    private final AuthUserExtractorPort authUserExtractorPort;

    private final CredentialRepository credentialRepository;

    @Transactional
    public void deleteCredential(String credentialId) {
        User user = authUserExtractorPort.extractUser()
                .orElseThrow(UserDoesNotExist::new);

        Collection<Credential> credentials = credentialRepository.findByUserIdForUpdate(user.getId());
        Credential credential = credentials.stream()
                .filter(item -> item.getId().equals(credentialId))
                .findFirst()
                .orElseThrow(() -> new CredentialNotFoundException(credentialId));

        if (credentials.size() <= 1) {
            throw new CannotDeleteLastCredentialException();
        }

        credentialRepository.delete(credential);
        log.info("Deleted credential {} for user {}", credentialId, user.getId());
    }

}
