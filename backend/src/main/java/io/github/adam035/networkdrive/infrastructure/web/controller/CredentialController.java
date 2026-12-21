package io.github.adam035.networkdrive.infrastructure.web.controller;

import io.github.adam035.networkdrive.application.dto.CredentialResult;
import io.github.adam035.networkdrive.application.dto.FinishCredentialRegistrationCommand;
import io.github.adam035.networkdrive.application.dto.StartRegistrationResult;
import io.github.adam035.networkdrive.application.usecase.DeleteCredentialUseCase;
import io.github.adam035.networkdrive.application.usecase.FinishCredentialRegistrationUseCase;
import io.github.adam035.networkdrive.application.usecase.GetUserCredentialsUseCase;
import io.github.adam035.networkdrive.application.usecase.StartCredentialRegistrationUseCase;
import io.github.adam035.networkdrive.infrastructure.web.dto.FinishCredentialRegistrationRequest;
import io.github.adam035.networkdrive.infrastructure.web.dto.StartRegistrationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user/me/credentials")
public class CredentialController {

    private final StartCredentialRegistrationUseCase startCredentialRegistrationUseCase;

    private final FinishCredentialRegistrationUseCase finishCredentialRegistrationUseCase;

    private final GetUserCredentialsUseCase getUserCredentialsUseCase;

    private final DeleteCredentialUseCase deleteCredentialUseCase;

    @GetMapping
    public Collection<CredentialResult> getUserCredentials() {
        return getUserCredentialsUseCase.getUserCredentials();
    }

    @PostMapping("/start")
    public StartRegistrationResponse startCredentialRegistration() {
        StartRegistrationResult result = startCredentialRegistrationUseCase.startCredentialRegistration();
        return new StartRegistrationResponse(result.jwtToken());
    }

    @PostMapping("/finish")
    public CredentialResult finishCredentialRegistration(@RequestBody FinishCredentialRegistrationRequest request) {
        return finishCredentialRegistrationUseCase.finishCredentialRegistration(
                new FinishCredentialRegistrationCommand(request.jwtToken(), request.publicKeyCredential())
        );
    }

    @DeleteMapping("/{credentialId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCredential(@PathVariable String credentialId) {
        deleteCredentialUseCase.deleteCredential(credentialId);
    }

}
