package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.CompleteDeviceEnrollmentCommand;
import io.github.adam035.networkdrive.application.dto.DeviceEnrollmentResult;
import io.github.adam035.networkdrive.application.exception.UnauthorizedException;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.domain.exception.DeviceEnrollmentRequestNotFoundException;
import io.github.adam035.networkdrive.domain.exception.DirectoryIsNotVolumeException;
import io.github.adam035.networkdrive.domain.exception.UserDoesNotExist;
import io.github.adam035.networkdrive.domain.model.DeviceEnrollmentRequest;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.DeviceEnrollmentRequestRepository;
import io.github.adam035.networkdrive.domain.service.AccessService;
import io.github.adam035.networkdrive.domain.service.DeviceService;
import io.github.adam035.networkdrive.domain.service.DirectoryService;
import io.github.adam035.networkdrive.domain.service.VolumeKeyEnvelopeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import static io.github.adam035.networkdrive.application.dto.DeviceEnrollmentResult.Status.COMPLETED;

@Component
@RequiredArgsConstructor
public class CompleteDeviceEnrollmentUseCase {

    private final AuthUserExtractorPort authUserExtractorPort;

    private final AccessService accessService;

    private final DirectoryService directoryService;

    private final VolumeKeyEnvelopeService volumeKeyEnvelopeService;

    private final DeviceService deviceService;

    private final DeviceEnrollmentRequestRepository deviceEnrollmentRequestRepository;

    public DeviceEnrollmentResult completeDeviceEnrollment(
            CompleteDeviceEnrollmentCommand completeDeviceEnrollmentCommand
    ) {
        User user = authUserExtractorPort.extractUser()
                .orElseThrow(UserDoesNotExist::new);

        String requestId = completeDeviceEnrollmentCommand.requestId();
        DeviceEnrollmentRequest request = deviceEnrollmentRequestRepository.findById(requestId)
                .orElseThrow(() -> new DeviceEnrollmentRequestNotFoundException(requestId));

        if (!accessService.canAccess(request.getVolume(), user)) {
            throw new UnauthorizedException();
        }

        if (!directoryService.isVolume(request.getVolume())) {
            throw new DirectoryIsNotVolumeException(request.getVolume().getId());
        }

        byte[] encryptedVolumeKey = completeDeviceEnrollmentCommand.encryptedVolumeKey();
        volumeKeyEnvelopeService.createVolumeKeyEnvelope(request.getVolume(), encryptedVolumeKey, request.getDevice(), null);
        deviceService.enroll(request, encryptedVolumeKey);

        return new DeviceEnrollmentResult(request.getDevice().getId(), null, COMPLETED);
    }

}
