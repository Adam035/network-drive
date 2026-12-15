package io.github.adam035.networkdrive.infrastructure.persistence.mapper;

import io.github.adam035.networkdrive.domain.model.DeviceEnrollmentRequest;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.DeviceEnrollmentRequestEntity;
import org.mapstruct.Mapper;

@Mapper(
        componentModel = "spring",
        uses = {
                DirectoryMapper.class,
                DeviceMapper.class
        }
)
public interface DeviceEnrollmentRequestMapper {

    DeviceEnrollmentRequest mapToModel(DeviceEnrollmentRequestEntity source);

    DeviceEnrollmentRequestEntity mapToEntity(DeviceEnrollmentRequest source);

}
