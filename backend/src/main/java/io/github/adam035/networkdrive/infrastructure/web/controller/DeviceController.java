package io.github.adam035.networkdrive.infrastructure.web.controller;

import io.github.adam035.networkdrive.application.dto.CompleteDeviceEnrollmentCommand;
import io.github.adam035.networkdrive.application.dto.DeviceEnrollmentResult;
import io.github.adam035.networkdrive.application.dto.VolumeKeyRewrapTask;
import io.github.adam035.networkdrive.application.dto.DeviceResult;
import io.github.adam035.networkdrive.application.usecase.CompleteDeviceEnrollmentUseCase;
import io.github.adam035.networkdrive.application.usecase.GetDeviceEnrollmentsUseCase;
import io.github.adam035.networkdrive.application.usecase.InitializeDeviceEnrollmentUseCase;
import io.github.adam035.networkdrive.application.usecase.GetUserDevicesUseCase;
import io.github.adam035.networkdrive.infrastructure.web.dto.DeviceEnrollmentRequest;
import io.github.adam035.networkdrive.infrastructure.web.mapper.DeviceEnrollmentMapper;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@AllArgsConstructor
@RequestMapping("/api/device")
public class DeviceController {

    private final InitializeDeviceEnrollmentUseCase initializeDeviceEnrollmentUseCase;

    private final CompleteDeviceEnrollmentUseCase completeDeviceEnrollmentUseCase;

    private final GetDeviceEnrollmentsUseCase getDeviceEnrollmentsUseCase;

    private final DeviceEnrollmentMapper deviceEnrollmentMapper;

    private final GetUserDevicesUseCase getUserDevicesUseCase;

    @GetMapping
    public Collection<DeviceResult> getUserDevices() {
        return getUserDevicesUseCase.getUserDevices();
    }

    @PostMapping("/enroll/initialize")
    public DeviceEnrollmentResult initializeEnroll(@RequestBody DeviceEnrollmentRequest deviceEnrollmentRequest) {
        return initializeDeviceEnrollmentUseCase.initializeDeviceEnrollment(
                deviceEnrollmentMapper.mapToDeviceEnrollmentRequest(deviceEnrollmentRequest)
        );
    }

    @PostMapping("/enroll/complete")
    public DeviceEnrollmentResult completeEnroll(
            @RequestHeader("X-Device-Id") String sourceDeviceId,
            @RequestBody CompleteDeviceEnrollmentCommand completeDeviceEnrollmentCommand
    ) {
        return completeDeviceEnrollmentUseCase.completeDeviceEnrollment(sourceDeviceId, completeDeviceEnrollmentCommand);
    }

    @GetMapping("/enrollments")
    public Collection<VolumeKeyRewrapTask> getEnrollments(@RequestHeader("X-Device-Id") String deviceId) {
        return getDeviceEnrollmentsUseCase.getPendingDeviceEnrollments(deviceId);
    }

}
