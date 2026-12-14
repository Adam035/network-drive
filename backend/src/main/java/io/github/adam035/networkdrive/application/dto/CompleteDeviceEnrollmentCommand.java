package io.github.adam035.networkdrive.application.dto;

public record CompleteDeviceEnrollmentCommand(
        String requestId,
        byte[] encryptedVolumeKey
) {
}
