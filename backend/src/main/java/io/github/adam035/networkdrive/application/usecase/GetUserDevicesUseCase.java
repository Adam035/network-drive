package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.DeviceResult;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.domain.exception.UserDoesNotExist;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.service.DeviceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

@Component
@RequiredArgsConstructor
public class GetUserDevicesUseCase {

    private final AuthUserExtractorPort authUserExtractorPort;

    private final DeviceService deviceService;

    @Transactional(readOnly = true)
    public Collection<DeviceResult> getUserDevices() {
        User user = authUserExtractorPort.extractUser()
                .orElseThrow(UserDoesNotExist::new);

        return deviceService.getDevices(user).stream()
                .map(device -> new DeviceResult(device.getId(), device.getCreatedAt()))
                .toList();
    }

}
