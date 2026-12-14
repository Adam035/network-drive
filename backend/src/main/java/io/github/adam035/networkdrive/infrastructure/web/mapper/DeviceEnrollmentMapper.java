package io.github.adam035.networkdrive.infrastructure.web.mapper;

import io.github.adam035.networkdrive.application.dto.InitializeDeviceEnrollmentCommand;
import io.github.adam035.networkdrive.infrastructure.web.dto.DeviceEnrollmentRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DeviceEnrollmentMapper {

    @Mapping(
            target = "publicKey",
            expression = "java(java.util.Base64.getUrlDecoder().decode(deviceEnrollmentRequest.publicKeyBase64Url()))"
    )
    InitializeDeviceEnrollmentCommand mapToDeviceEnrollmentRequest(DeviceEnrollmentRequest deviceEnrollmentRequest);

}
