package io.github.adam035.networkdrive.domain.service;

import io.github.adam035.networkdrive.domain.model.Device;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.RecoveryKey;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.model.VolumeKeyEnvelope;
import io.github.adam035.networkdrive.domain.repository.VolumeKeyEnvelopeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static io.github.adam035.networkdrive.domain.model.VolumeKeyEnvelope.Status.ACTIVE;

@Service
@RequiredArgsConstructor
public class VolumeKeyEnvelopeService {

    private final VolumeKeyEnvelopeRepository volumeKeyEnvelopeRepository;

    public VolumeKeyEnvelope createVolumeKeyEnvelope(
            Directory volume,
            byte[] encryptedKey,
            Device device,
            RecoveryKey recoveryKey
    ) {
        VolumeKeyEnvelope volumeKeyEnvelope = new VolumeKeyEnvelope();
        volumeKeyEnvelope.setVolume(volume);
        volumeKeyEnvelope.setEncryptedKey(encryptedKey);
        volumeKeyEnvelope.setDevice(device);
        volumeKeyEnvelope.setRecoveryKey(recoveryKey);
        volumeKeyEnvelope.setStatus(ACTIVE);

        return volumeKeyEnvelopeRepository.save(volumeKeyEnvelope);
    }

    public Optional<VolumeKeyEnvelope> findActiveForDevice(Directory volume, Device device) {
        return volumeKeyEnvelopeRepository.findByVolumeAndDeviceAndStatus(volume, device, ACTIVE);
    }

    public void retireActiveForUser(User user, Directory volume) {
        volumeKeyEnvelopeRepository.retireActiveForUser(user.getId(), volume.getId());
    }

}
