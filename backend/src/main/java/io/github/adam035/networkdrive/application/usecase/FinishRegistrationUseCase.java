package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.FinishRegistrationCommand;
import io.github.adam035.networkdrive.application.dto.FinishRegistrationResult;
import io.github.adam035.networkdrive.application.mapper.CredentialMapper;
import io.github.adam035.networkdrive.application.service.CredentialRegistrationService;
import io.github.adam035.networkdrive.domain.model.Credential;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.service.UserService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

import static io.github.adam035.networkdrive.application.service.CredentialRegistrationService.ACCOUNT_REGISTRATION;

@Slf4j
@Service
@AllArgsConstructor
public class FinishRegistrationUseCase {

    private final CredentialRegistrationService credentialRegistrationService;

    private final CredentialMapper credentialMapper;

    private final UserService userService;

    public FinishRegistrationResult finishRegistration(FinishRegistrationCommand finishRegistrationCommand) {
        log.info("Finishing registration");
        User user = finishRegistrationCommand.user();
        CredentialRegistrationService.CompletedRegistration completed = credentialRegistrationService.finishRegistration(
                finishRegistrationCommand.jwtToken(),
                user.getUsername(),
                ACCOUNT_REGISTRATION,
                finishRegistrationCommand.publicKeyCredential()
        );

        createUser(user, completed);

        return new FinishRegistrationResult(
                String.format("%s has been registered successfully", user.getUsername())
        );
    }

    private void createUser(
            User user,
            CredentialRegistrationService.CompletedRegistration completed
    ) {
        String id = new String(completed.request().getUser().getId().getBytes(), StandardCharsets.UTF_8);
        Credential credential = credentialMapper.mapToCredential(id, completed.result());

        userService.registerUser(id, user, credential);
        log.info("Registered user {} with initial volume", id);
    }

}
