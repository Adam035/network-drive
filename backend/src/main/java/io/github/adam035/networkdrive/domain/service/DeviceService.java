package io.github.adam035.networkdrive.domain.service;

import io.github.adam035.networkdrive.domain.model.Device;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.DeviceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeviceService {

    private final DeviceRepository deviceRepository;

    public Device registerDevice(User user, byte[] publicKey) {
        Device device = new Device();
        device.setUser(user);
        device.setPublicKey(publicKey);

        return deviceRepository.save(device);
    }

}
