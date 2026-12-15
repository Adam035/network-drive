package io.github.adam035.desktopfs.application.usecase;

import io.github.adam035.desktopfs.application.auth.AuthSession;
import io.github.adam035.desktopfs.application.dto.VolumeKeyRewrapTask;
import io.github.adam035.desktopfs.application.port.AsymmetricEncryptionPort;
import io.github.adam035.desktopfs.application.port.AuthTokenPort;
import io.github.adam035.desktopfs.application.port.DeviceEnrollmentPort;
import io.github.adam035.desktopfs.application.port.SecureStorePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProcessDeviceEnrollmentsUseCase {

    private final AuthSession authSession;

    private final AuthTokenPort authTokenPort;

    private final SecureStorePort secureStorePort;

    private final DeviceEnrollmentPort deviceEnrollmentPort;

    private final AsymmetricEncryptionPort asymmetricEncryptionPort;

    public void processPendingDeviceEnrollments() {
        Optional<byte[]> storedDeviceId = secureStorePort.get("device-id");
        Optional<byte[]> storedPrivateKey = secureStorePort.get("device-private-key");
        Optional<String> refreshToken = authSession.getRefreshToken();

        if (storedDeviceId.isEmpty() || storedPrivateKey.isEmpty() || refreshToken.isEmpty()) {
            return;
        }

        byte[] privateKey = storedPrivateKey.get();

        try {
            authTokenPort.rotateAuthTokens(refreshToken.get());

            String deviceId = new String(storedDeviceId.get(), StandardCharsets.UTF_8);

            for (VolumeKeyRewrapTask task : deviceEnrollmentPort.getPendingDeviceEnrollments(deviceId)) {
                try {
                    byte[] volumeKey = asymmetricEncryptionPort.decrypt(task.encryptedVolumeKey(), privateKey);

                    try {
                        if (volumeKey.length != 32) {
                            throw new IllegalStateException("Volume key must have 32 bytes");
                        }

                        byte[] encryptedVolumeKey = asymmetricEncryptionPort.encrypt(
                                volumeKey,
                                task.newDevicePublicKey()
                        );
                        deviceEnrollmentPort.completeDeviceEnrollment(deviceId, task.requestId(), encryptedVolumeKey);
                        log.info("Completed device enrollment request {}", task.requestId());
                    } finally {
                        Arrays.fill(volumeKey, (byte) 0);
                    }
                } catch (RuntimeException e) {
                    log.warn("Could not complete device enrollment request {}", task.requestId(), e);
                }
            }
        } finally {
            Arrays.fill(privateKey, (byte) 0);
        }
    }

}
