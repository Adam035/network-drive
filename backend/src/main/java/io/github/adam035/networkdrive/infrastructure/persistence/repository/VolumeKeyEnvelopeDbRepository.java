package io.github.adam035.networkdrive.infrastructure.persistence.repository;

import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.VolumeKeyEnvelope;
import io.github.adam035.networkdrive.domain.repository.VolumeKeyEnvelopeRepository;
import io.github.adam035.networkdrive.infrastructure.persistence.mapper.DirectoryMapper;
import io.github.adam035.networkdrive.infrastructure.persistence.mapper.VolumeKeyEnvelopeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VolumeKeyEnvelopeDbRepository implements VolumeKeyEnvelopeRepository {

    private final VolumeKeyEnvelopeJpaRepository volumeKeyEnvelopeJpaRepository;

    private final VolumeKeyEnvelopeMapper volumeKeyEnvelopeMapper;

    private final DirectoryMapper directoryMapper;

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

}
