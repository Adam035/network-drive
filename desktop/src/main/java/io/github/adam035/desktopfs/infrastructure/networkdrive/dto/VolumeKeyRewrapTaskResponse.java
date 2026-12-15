package io.github.adam035.desktopfs.infrastructure.networkdrive.dto;

public record VolumeKeyRewrapTaskResponse(
        String requestId,
        String newDevicePublicKey,
        String encryptedVolumeKey
) {
}
