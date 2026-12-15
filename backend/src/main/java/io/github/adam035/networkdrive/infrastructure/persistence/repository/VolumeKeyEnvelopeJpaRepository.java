package io.github.adam035.networkdrive.infrastructure.persistence.repository;

import io.github.adam035.networkdrive.infrastructure.persistence.entity.DirectoryEntity;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.DeviceEntity;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.VolumeKeyEnvelopeEntity;
import io.github.adam035.networkdrive.domain.model.VolumeKeyEnvelope;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
interface VolumeKeyEnvelopeJpaRepository extends JpaRepository<VolumeKeyEnvelopeEntity, String> {

    long countByVolume(DirectoryEntity volume);

    Optional<VolumeKeyEnvelopeEntity> findByVolumeAndDeviceAndStatus(
            DirectoryEntity volume,
            DeviceEntity device,
            VolumeKeyEnvelope.Status status
    );

}
