package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.CredentialResult;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.domain.exception.UserDoesNotExist;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.CredentialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

@Component
@RequiredArgsConstructor
public class GetUserCredentialsUseCase {

    private final AuthUserExtractorPort authUserExtractorPort;

    private final CredentialRepository credentialRepository;

    @Transactional(readOnly = true)
    public Collection<CredentialResult> getUserCredentials() {
        User user = authUserExtractorPort.extractUser()
                .orElseThrow(UserDoesNotExist::new);

        return credentialRepository.findByUserId(user.getId()).stream()
                .map(credential -> new CredentialResult(credential.getId(), credential.getCreatedAt()))
                .toList();
    }

}
