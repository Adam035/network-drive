package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.VolumeKeyRewrapTask;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.domain.exception.UserDoesNotExist;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.service.DeviceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Component
@RequiredArgsConstructor
public class GetDeviceEnrollmentsUseCase {

    private final AuthUserExtractorPort authUserExtractorPort;

    private final DeviceService deviceService;

    public Collection<VolumeKeyRewrapTask> getPendingDeviceEnrollments(String deviceId) {
        User user = authUserExtractorPort.extractUser()
                .orElseThrow(UserDoesNotExist::new);

        deviceService.getPendingRequests(user)
                .stream()
                .map(request -> new VolumeKeyRewrapTask(
                        request.getId(),
                        request.getDevice().getId(),
                        request.getVolume()
                ))

    }

}
