package io.github.adam035.networkdrive.domain.repository;

import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.Device;
import io.github.adam035.networkdrive.domain.model.VolumeKeyEnvelope;

import java.util.Optional;

public interface VolumeKeyEnvelopeRepository {

    VolumeKeyEnvelope save(VolumeKeyEnvelope volumeKeyEnvelope);

    long countByVolume(Directory volume);

    Optional<VolumeKeyEnvelope> findByVolumeAndDeviceAndStatus(
            Directory volume,
            Device device,
            VolumeKeyEnvelope.Status status
    );

    void retireActiveForUser(String userId, String volumeId);

}
