package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.RegisterDeviceCommand;
import io.github.adam035.networkdrive.application.dto.RegisterDeviceResult;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.domain.exception.UserDoesNotExist;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.service.DeviceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RegisterDeviceUseCase {

    private final AuthUserExtractorPort authUserExtractorPort;

    private final DeviceService deviceService;

    public RegisterDeviceResult registerDevice(RegisterDeviceCommand registerDeviceCommand) {
        User user = authUserExtractorPort.extractUser()
                .orElseThrow(UserDoesNotExist::new);

        String deviceId = deviceService.registerDevice(user, registerDeviceCommand.publicKey()).getId();

        return new RegisterDeviceResult(deviceId);
    }

}
