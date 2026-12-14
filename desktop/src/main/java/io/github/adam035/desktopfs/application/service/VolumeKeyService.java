package io.github.adam035.desktopfs.application.service;

import io.github.adam035.desktopfs.application.port.AsymmetricEncryptionPort;
import io.github.adam035.desktopfs.application.port.SecureStorePort;
import io.github.adam035.desktopfs.application.port.VolumeKeyPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

@Service
@RequiredArgsConstructor
public class VolumeKeyService {

    private final SecureStorePort secureStorePort;

    private final VolumeKeyPort volumeKeyPort;

    private final AsymmetricEncryptionPort asymmetricEncryptionPort;

    public byte[] getVolumeKey(String volumeLabel) {
        byte[] deviceId = secureStorePort.get("device-id")
                .orElseThrow(() -> new IllegalStateException("Device ID is not available"));
        byte[] privateKey = secureStorePort.get("device-private-key")
                .orElseThrow(() -> new IllegalStateException("Device private key is not available"));

        try {
            byte[] encryptedVolumeKey = volumeKeyPort.getEncryptedVolumeKey(
                    volumeLabel,
                    new String(deviceId, StandardCharsets.UTF_8)
            );
            byte[] volumeKey = asymmetricEncryptionPort.decrypt(encryptedVolumeKey, privateKey);

            if (volumeKey.length != 32) {
                Arrays.fill(volumeKey, (byte) 0);
                throw new IllegalStateException("Volume key must have 32 bytes");
            }

            return volumeKey;
        } finally {
            Arrays.fill(privateKey, (byte) 0);
        }
    }

}
