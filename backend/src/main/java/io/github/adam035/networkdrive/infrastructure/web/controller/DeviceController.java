package io.github.adam035.networkdrive.infrastructure.web.controller;

import io.github.adam035.networkdrive.application.dto.CompleteDeviceEnrollmentCommand;
import io.github.adam035.networkdrive.application.dto.DeviceEnrollmentResult;
import io.github.adam035.networkdrive.application.usecase.CompleteDeviceEnrollmentUseCase;
import io.github.adam035.networkdrive.application.usecase.InitializeDeviceEnrollmentUseCase;
import io.github.adam035.networkdrive.infrastructure.web.dto.DeviceEnrollmentRequest;
import io.github.adam035.networkdrive.infrastructure.web.mapper.DeviceEnrollmentMapper;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping("/api/device")
public class DeviceController {

    private final InitializeDeviceEnrollmentUseCase initializeDeviceEnrollmentUseCase;

    private final CompleteDeviceEnrollmentUseCase completeDeviceEnrollmentUseCase;

    private final DeviceEnrollmentMapper deviceEnrollmentMapper;

    @PostMapping("/enroll/initialize")
    public DeviceEnrollmentResult initializeEnroll(@RequestBody DeviceEnrollmentRequest deviceEnrollmentRequest) {
        return initializeDeviceEnrollmentUseCase.initializeDeviceEnrollment(
                deviceEnrollmentMapper.mapToDeviceEnrollmentRequest(deviceEnrollmentRequest)
        );
    }

    @PostMapping("/enroll/complete")
    public DeviceEnrollmentResult completeEnroll(
            @RequestBody CompleteDeviceEnrollmentCommand completeDeviceEnrollmentCommand
    ) {
        return completeDeviceEnrollmentUseCase.completeDeviceEnrollment(completeDeviceEnrollmentCommand);
    }

    @GetMapping("/enrollments")
    public DeviceEnrollmentResult checkEnrollments(@RequestHeader("X-Device-Id") String deviceId) {
        return completeDeviceEnrollmentUseCase.completeDeviceEnrollment(deviceId);
    }

}
