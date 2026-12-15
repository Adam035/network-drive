package io.github.adam035.networkdrive.application.dto;

public record VolumeKeyRewrapTask(
        String requestId,
        String newDevicePublicKey,
        String encryptedVolumeKey
) {
}
