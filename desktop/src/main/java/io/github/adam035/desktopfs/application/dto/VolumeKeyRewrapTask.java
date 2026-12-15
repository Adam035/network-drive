package io.github.adam035.desktopfs.application.dto;

public record VolumeKeyRewrapTask(
        String requestId,
        byte[] newDevicePublicKey,
        byte[] encryptedVolumeKey
) {
}
