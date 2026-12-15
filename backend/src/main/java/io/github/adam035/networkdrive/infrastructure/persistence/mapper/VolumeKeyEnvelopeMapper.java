package io.github.adam035.networkdrive.infrastructure.persistence.mapper;

import io.github.adam035.networkdrive.domain.model.VolumeKeyEnvelope;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.VolumeKeyEnvelopeEntity;
import org.mapstruct.Mapper;

@Mapper(
        componentModel = "spring",
        uses = {
                DirectoryMapper.class,
                DeviceMapper.class,
                RecoveryKeyMapper.class
        }
)
public interface VolumeKeyEnvelopeMapper {

    VolumeKeyEnvelope mapToModel(VolumeKeyEnvelopeEntity source);

    VolumeKeyEnvelopeEntity mapToEntity(VolumeKeyEnvelope source);

}
