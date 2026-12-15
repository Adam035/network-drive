package io.github.adam035.networkdrive.infrastructure.persistence.mapper;

import io.github.adam035.networkdrive.domain.model.Access;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.AccessEntity;
import org.mapstruct.Mapper;

@Mapper(
        componentModel = "spring",
        uses = {
                UserMapper.class,
                DirectoryMapper.class
        }
)
public interface AccessMapper {

    Access mapToModel(AccessEntity source);

    AccessEntity mapToEntity(Access source);

}
