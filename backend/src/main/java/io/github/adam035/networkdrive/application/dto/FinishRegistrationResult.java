package io.github.adam035.networkdrive.application.dto;

public record FinishRegistrationResult(
        String recoveryCodeBase64Url,
        String message
) {
}
