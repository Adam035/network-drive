package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.VolumeKeyRewrapTask;
import io.github.adam035.networkdrive.application.exception.UnauthorizedException;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.domain.exception.UserDoesNotExist;
import io.github.adam035.networkdrive.domain.model.Device;
import io.github.adam035.networkdrive.domain.model.DeviceEnrollmentRequest;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.DeviceRepository;
import io.github.adam035.networkdrive.domain.service.DeviceService;
import io.github.adam035.networkdrive.domain.service.VolumeKeyEnvelopeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;

@Component
@RequiredArgsConstructor
@Slf4j
public class GetDeviceEnrollmentsUseCase {

    private final AuthUserExtractorPort authUserExtractorPort;

    private final DeviceRepository deviceRepository;

    private final DeviceService deviceService;

    private final VolumeKeyEnvelopeService volumeKeyEnvelopeService;

    public Collection<VolumeKeyRewrapTask> getPendingDeviceEnrollments(String deviceId) {
        User user = authUserExtractorPort.extractUser()
                .orElseThrow(UserDoesNotExist::new);

        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(UnauthorizedException::new);

        if (!device.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException();
        }

        Collection<VolumeKeyRewrapTask> tasks = new ArrayList<>();

        for (DeviceEnrollmentRequest request : deviceService.getPendingRequests(user)) {
            if (request.getDevice().getId().equals(deviceId)) {
                continue;
            }

            volumeKeyEnvelopeService.findActiveForDevice(request.getVolume(), device)
                    .ifPresent(envelope -> tasks.add(new VolumeKeyRewrapTask(
                            request.getId(),
                            Base64.getUrlEncoder().encodeToString(request.getDevice().getPublicKey()),
                            Base64.getUrlEncoder().encodeToString(envelope.getEncryptedKey())
                    )));
        }

        if (!tasks.isEmpty()) {
            log.info("Found {} pending enrollment tasks for device {}", tasks.size(), deviceId);
        }
        return tasks;
    }

}
