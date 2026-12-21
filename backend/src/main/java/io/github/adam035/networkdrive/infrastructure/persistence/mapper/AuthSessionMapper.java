package io.github.adam035.networkdrive.infrastructure.persistence.mapper;

import io.github.adam035.networkdrive.domain.model.AuthSession;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.AuthSessionEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AuthSessionMapper {

    AuthSession mapToModel(AuthSessionEntity source);

    AuthSessionEntity mapToEntity(AuthSession source);

}
