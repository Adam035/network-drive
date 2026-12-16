package io.github.adam035.networkdrive.infrastructure.persistence.repository;

import io.github.adam035.networkdrive.domain.model.Device;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.VolumeKeyEnvelope;
import io.github.adam035.networkdrive.domain.repository.VolumeKeyEnvelopeRepository;
import io.github.adam035.networkdrive.infrastructure.persistence.mapper.DeviceMapper;
import io.github.adam035.networkdrive.infrastructure.persistence.mapper.DirectoryMapper;
import io.github.adam035.networkdrive.infrastructure.persistence.mapper.VolumeKeyEnvelopeMapper;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.DeviceEntity;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.DirectoryEntity;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.RecoveryKeyEntity;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.VolumeKeyEnvelopeEntity;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

import static io.github.adam035.networkdrive.domain.model.VolumeKeyEnvelope.Status.ACTIVE;
import static io.github.adam035.networkdrive.domain.model.VolumeKeyEnvelope.Status.RETIRED;

@Component
@RequiredArgsConstructor
public class VolumeKeyEnvelopeDbRepository implements VolumeKeyEnvelopeRepository {

    private final VolumeKeyEnvelopeJpaRepository volumeKeyEnvelopeJpaRepository;

    private final VolumeKeyEnvelopeMapper volumeKeyEnvelopeMapper;

    private final DirectoryMapper directoryMapper;

    private final DeviceMapper deviceMapper;

    private final EntityManager entityManager;

    @Override
    public VolumeKeyEnvelope save(VolumeKeyEnvelope volumeKeyEnvelope) {
        VolumeKeyEnvelopeEntity entity = volumeKeyEnvelopeMapper.mapToEntity(volumeKeyEnvelope);
        entity.setVolume(entityManager.getReference(DirectoryEntity.class, volumeKeyEnvelope.getVolume().getId()));

        if (volumeKeyEnvelope.getDevice() != null) {
            entity.setDevice(entityManager.getReference(DeviceEntity.class, volumeKeyEnvelope.getDevice().getId()));
        }

        if (volumeKeyEnvelope.getRecoveryKey() != null) {
            entity.setRecoveryKey(entityManager.getReference(RecoveryKeyEntity.class, volumeKeyEnvelope.getRecoveryKey().getId()));
        }

        return volumeKeyEnvelopeMapper.mapToModel(
                volumeKeyEnvelopeJpaRepository.save(entity)
        );
    }

    @Override
    public long countByVolume(Directory volume) {
        return volumeKeyEnvelopeJpaRepository.countByVolume(directoryMapper.mapToEntity(volume));
    }

    @Override
    public Optional<VolumeKeyEnvelope> findByVolumeAndDeviceAndStatus(
            Directory volume,
            Device device,
            VolumeKeyEnvelope.Status status
    ) {
        return volumeKeyEnvelopeJpaRepository.findByVolumeAndDeviceAndStatus(
                directoryMapper.mapToEntity(volume),
                deviceMapper.mapToEntity(device),
                status
        ).map(volumeKeyEnvelopeMapper::mapToModel);
    }

    @Override
    public void retireActiveForUser(String userId, String volumeId) {
        volumeKeyEnvelopeJpaRepository.retireActiveForUser(userId, volumeId, ACTIVE, RETIRED);
    }

}
