package io.github.adam035.networkdrive.infrastructure.persistence.mapper;

import io.github.adam035.networkdrive.domain.model.RecoveryKey;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.RecoveryKeyEntity;
import org.mapstruct.Mapper;

@Mapper(
        componentModel = "spring",
        uses = UserMapper.class
)
public interface RecoveryKeyMapper {

    RecoveryKey mapToModel(RecoveryKeyEntity source);

    RecoveryKeyEntity mapToEntity(RecoveryKey source);

}
