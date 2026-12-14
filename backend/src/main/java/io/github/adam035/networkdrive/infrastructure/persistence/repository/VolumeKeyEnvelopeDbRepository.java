package io.github.adam035.networkdrive.infrastructure.persistence.repository;

import io.github.adam035.networkdrive.domain.model.Device;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.VolumeKeyEnvelope;
import io.github.adam035.networkdrive.domain.repository.VolumeKeyEnvelopeRepository;
import io.github.adam035.networkdrive.infrastructure.persistence.mapper.DeviceMapper;
import io.github.adam035.networkdrive.infrastructure.persistence.mapper.DirectoryMapper;
import io.github.adam035.networkdrive.infrastructure.persistence.mapper.VolumeKeyEnvelopeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class VolumeKeyEnvelopeDbRepository implements VolumeKeyEnvelopeRepository {

    private final VolumeKeyEnvelopeJpaRepository volumeKeyEnvelopeJpaRepository;

    private final VolumeKeyEnvelopeMapper volumeKeyEnvelopeMapper;

    private final DirectoryMapper directoryMapper;

    private final DeviceMapper deviceMapper;

    @Override
    public VolumeKeyEnvelope save(VolumeKeyEnvelope volumeKeyEnvelope) {
        return volumeKeyEnvelopeMapper.mapToModel(
                volumeKeyEnvelopeJpaRepository.save(volumeKeyEnvelopeMapper.mapToEntity(volumeKeyEnvelope))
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

}
