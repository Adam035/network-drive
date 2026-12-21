package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.StartRegistrationCommand;
import io.github.adam035.networkdrive.application.dto.StartRegistrationResult;
import io.github.adam035.networkdrive.application.service.CredentialRegistrationService;
import io.github.adam035.networkdrive.domain.exception.UserAlreadyExistsException;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.service.UserService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

import static io.github.adam035.networkdrive.application.service.CredentialRegistrationService.ACCOUNT_REGISTRATION;

@Slf4j
@Service
@AllArgsConstructor
public class StartRegistrationUseCase {

    private final UserService userService;

    private final CredentialRegistrationService credentialRegistrationService;

    public StartRegistrationResult startRegistration(StartRegistrationCommand startRegistrationCommand) {
        log.info("Starting registration");
        User user = startRegistrationCommand.user();
        user.setId(UUID.randomUUID().toString());

        if (!userService.isRegistrationAllowed(user)) {
            throw new UserAlreadyExistsException(
                    String.format("User with username %s already exists", user.getUsername())
            );
        }

        return new StartRegistrationResult(
                credentialRegistrationService.startRegistration(user, user.getUsername(), ACCOUNT_REGISTRATION)
        );
    }

}
