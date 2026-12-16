package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.CompleteDeviceEnrollmentCommand;
import io.github.adam035.networkdrive.application.dto.DeviceEnrollmentResult;
import io.github.adam035.networkdrive.application.exception.UnauthorizedException;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.domain.exception.DeviceEnrollmentRequestNotFoundException;
import io.github.adam035.networkdrive.domain.exception.DirectoryIsNotVolumeException;
import io.github.adam035.networkdrive.domain.exception.UserDoesNotExist;
import io.github.adam035.networkdrive.domain.model.DeviceEnrollmentRequest;
import io.github.adam035.networkdrive.domain.model.Device;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.DeviceEnrollmentRequestRepository;
import io.github.adam035.networkdrive.domain.repository.DeviceRepository;
import io.github.adam035.networkdrive.domain.service.AccessService;
import io.github.adam035.networkdrive.domain.service.DeviceService;
import io.github.adam035.networkdrive.domain.service.DirectoryService;
import io.github.adam035.networkdrive.domain.service.VolumeKeyEnvelopeService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static io.github.adam035.networkdrive.application.dto.DeviceEnrollmentResult.Status.COMPLETED;

@Component
@RequiredArgsConstructor
@Slf4j
public class CompleteDeviceEnrollmentUseCase {

    private final AuthUserExtractorPort authUserExtractorPort;

    private final AccessService accessService;

    private final DirectoryService directoryService;

    private final DeviceRepository deviceRepository;

    private final VolumeKeyEnvelopeService volumeKeyEnvelopeService;

    private final DeviceService deviceService;

    private final DeviceEnrollmentRequestRepository deviceEnrollmentRequestRepository;

    @Transactional
    public DeviceEnrollmentResult completeDeviceEnrollment(
            String sourceDeviceId,
            CompleteDeviceEnrollmentCommand completeDeviceEnrollmentCommand
    ) {
        User user = authUserExtractorPort.extractUser()
                .orElseThrow(UserDoesNotExist::new);

        String requestId = completeDeviceEnrollmentCommand.requestId();
        DeviceEnrollmentRequest request = deviceEnrollmentRequestRepository.findByIdForUpdate(requestId)
                .orElseThrow(() -> new DeviceEnrollmentRequestNotFoundException(requestId));

        Device sourceDevice = deviceRepository.findById(sourceDeviceId)
                .orElseThrow(UnauthorizedException::new);

        if (!sourceDevice.getUser().getId().equals(user.getId())
                || sourceDevice.getId().equals(request.getDevice().getId())
                || volumeKeyEnvelopeService.findActiveForDevice(request.getVolume(), sourceDevice).isEmpty()) {
            throw new UnauthorizedException();
        }

        if (!accessService.canAccess(request.getVolume(), user)) {
            throw new UnauthorizedException();
        }

        if (!accessService.canAccess(request.getVolume(), request.getDevice().getUser())) {
            throw new UnauthorizedException();
        }

        if (!directoryService.isVolume(request.getVolume())) {
            throw new DirectoryIsNotVolumeException(request.getVolume().getId());
        }

        byte[] encryptedVolumeKey = completeDeviceEnrollmentCommand.encryptedVolumeKey();
        if (encryptedVolumeKey == null || encryptedVolumeKey.length == 0) {
            throw new IllegalArgumentException("Encrypted volume key is required");
        }

        deviceService.enroll(request, encryptedVolumeKey);
        String deviceId = request.getDevice().getId();
        log.info("Completed enrollment request {} for device {}", requestId, deviceId);

        return new DeviceEnrollmentResult(deviceId, null, COMPLETED);
    }

}
