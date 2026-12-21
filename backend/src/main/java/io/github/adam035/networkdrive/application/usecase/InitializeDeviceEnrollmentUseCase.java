package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.InitializeDeviceEnrollmentCommand;
import io.github.adam035.networkdrive.application.dto.KeyPair;
import io.github.adam035.networkdrive.application.dto.DeviceEnrollmentResult;
import io.github.adam035.networkdrive.application.port.AsymmetricEncryptionPort;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.application.port.KeyGeneratorPort;
import io.github.adam035.networkdrive.application.port.SymmetricEncryptionPort;
import io.github.adam035.networkdrive.domain.exception.UserDoesNotExist;
import io.github.adam035.networkdrive.domain.model.*;
import io.github.adam035.networkdrive.domain.service.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;

import static io.github.adam035.networkdrive.application.dto.DeviceEnrollmentResult.Status.COMPLETED;
import static io.github.adam035.networkdrive.application.dto.DeviceEnrollmentResult.Status.PENDING;

@Component
@RequiredArgsConstructor
@Slf4j
public class InitializeDeviceEnrollmentUseCase {

    private final AuthUserExtractorPort authUserExtractorPort;

    private final AsymmetricEncryptionPort asymmetricEncryptionPort;

    private final SymmetricEncryptionPort symmetricEncryptionPort;

    private final KeyGeneratorPort keyGeneratorPort;

    private final SecureRandom secureRandom;

    private final DirectoryService directoryService;

    private final AccessService accessService;

    private final DeviceService deviceService;

    private final RecoveryKeyService recoveryKeyService;

    private final VolumeKeyEnvelopeService volumeKeyEnvelopeService;

    @Transactional
    public DeviceEnrollmentResult initializeDeviceEnrollment(
            InitializeDeviceEnrollmentCommand initializeDeviceEnrollmentCommand
    ) {
        User user = authUserExtractorPort.extractUser()
                .orElseThrow(UserDoesNotExist::new);

        Directory volume = directoryService.getVolume(user);
        Device device = deviceService.registerDevice(user, initializeDeviceEnrollmentCommand.publicKey());

        if (directoryService.hasVolumeKey(volume)) {
            deviceService.requestEnrollmentIfNeeded(device, volume);
            requestSharedVolumeEnrollments(user, device, volume);
            log.info("Device {} enrollment {} for volume {}", device.getId(), PENDING, volume.getId());
            return new DeviceEnrollmentResult(device.getId(), null, PENDING);
        }

        byte[] recoveryCode = generateRandomBytes(32);
        createRecoveryKey(user, volume, device, recoveryCode);
        requestSharedVolumeEnrollments(user, device, volume);
        String recoveryCodeBase64 = Base64.getUrlEncoder().encodeToString(recoveryCode);
        log.info("Device {} enrollment {} for volume {}", device.getId(), COMPLETED, volume.getId());

        return new DeviceEnrollmentResult(device.getId(), recoveryCodeBase64, COMPLETED);
    }

    private void requestSharedVolumeEnrollments(User user, Device device, Directory ownVolume) {
        accessService.getAllAccesses(user).stream()
                .map(Access::getVolume)
                .filter(volume -> !volume.getId().equals(ownVolume.getId()))
                .forEach(volume -> deviceService.requestEnrollmentIfNeeded(device, volume));
    }

    private void createRecoveryKey(User user, Directory volume, Device device, byte[] recoveryCode) {
        byte[] volumeKey = generateRandomBytes(32);
        byte[] nonce = generateRandomBytes(12);

        KeyPair keyPair = keyGeneratorPort.generateKeyPair();
        byte[] encryptedPrivateKey = symmetricEncryptionPort.encrypt(keyPair.privateKey(), recoveryCode, nonce);
        RecoveryKey recoveryKey = recoveryKeyService.createRecoveryKey(
                user, keyPair.publicKey(), encryptedPrivateKey, nonce
        );

        byte[] encryptedVolumeKey = asymmetricEncryptionPort.encrypt(volumeKey, keyPair.publicKey());
        volumeKeyEnvelopeService.createVolumeKeyEnvelope(volume, encryptedVolumeKey, null, recoveryKey);

        byte[] encryptedDeviceVolumeKey = asymmetricEncryptionPort.encrypt(volumeKey, device.getPublicKey());
        volumeKeyEnvelopeService.createVolumeKeyEnvelope(volume, encryptedDeviceVolumeKey, device, null);
    }

    private byte[] generateRandomBytes(int length) {
        byte[] bytes = new byte[length];
        secureRandom.nextBytes(bytes);

        return bytes;
    }

}
