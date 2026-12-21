package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.StartRegistrationResult;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.application.service.CredentialRegistrationService;
import io.github.adam035.networkdrive.domain.exception.UserDoesNotExist;
import io.github.adam035.networkdrive.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import static io.github.adam035.networkdrive.application.service.CredentialRegistrationService.ADD_CREDENTIAL;

@Component
@RequiredArgsConstructor
public class StartCredentialRegistrationUseCase {

    private final AuthUserExtractorPort authUserExtractorPort;

    private final CredentialRegistrationService credentialRegistrationService;

    public StartRegistrationResult startCredentialRegistration() {
        User user = authUserExtractorPort.extractUser()
                .orElseThrow(UserDoesNotExist::new);

        return new StartRegistrationResult(
                credentialRegistrationService.startRegistration(user, user.getId(), ADD_CREDENTIAL)
        );
    }

}
