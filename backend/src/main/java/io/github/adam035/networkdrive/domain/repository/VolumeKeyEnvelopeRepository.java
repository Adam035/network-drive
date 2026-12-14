package io.github.adam035.networkdrive.domain.repository;

import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.VolumeKeyEnvelope;

public interface VolumeKeyEnvelopeRepository {

    VolumeKeyEnvelope save(VolumeKeyEnvelope volumeKeyEnvelope);

    long countByVolume(Directory volume);

}
