package io.github.adam035.desktopfs.infrastructure.networkdrive.dto;

public record CompleteDeviceEnrollmentRequest(
        String requestId,
        byte[] encryptedVolumeKey
) {
}
