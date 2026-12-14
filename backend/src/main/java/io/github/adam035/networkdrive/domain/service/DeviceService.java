package io.github.adam035.networkdrive.domain.service;

import io.github.adam035.networkdrive.domain.exception.DeviceEnrollmentRequestNotFoundException;
import io.github.adam035.networkdrive.domain.exception.DirectoryIsNotVolumeException;
import io.github.adam035.networkdrive.domain.model.Device;
import io.github.adam035.networkdrive.domain.model.DeviceEnrollmentRequest;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.DeviceEnrollmentRequestRepository;
import io.github.adam035.networkdrive.domain.repository.DeviceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.TemporalAmount;
import java.util.Collection;

import static io.github.adam035.networkdrive.domain.model.DeviceEnrollmentRequest.Status.COMPLETED;
import static io.github.adam035.networkdrive.domain.model.DeviceEnrollmentRequest.Status.PENDING;

@Service
@RequiredArgsConstructor
public class DeviceService {

    private final static TemporalAmount TTL = Duration.ofHours(24);

    private final Clock clock;

    private final DeviceRepository deviceRepository;

    private final DeviceEnrollmentRequestRepository deviceEnrollmentRequestRepository;

    private final DirectoryService directoryService;

    private final VolumeKeyEnvelopeService volumeKeyEnvelopeService;

    public Device registerDevice(User user, byte[] publicKey) {
        Device device = new Device();
        device.setUser(user);
        device.setPublicKey(publicKey);

        return deviceRepository.save(device);
    }

    public DeviceEnrollmentRequest createDeviceEnrollmentRequest(Device device, Directory volume) {
        if (!directoryService.isVolume(volume)) {
            throw new DirectoryIsNotVolumeException(volume.getId());
        }

        DeviceEnrollmentRequest deviceEnrollmentRequest = new DeviceEnrollmentRequest();
        deviceEnrollmentRequest.setDevice(device);
        deviceEnrollmentRequest.setVolume(volume);
        deviceEnrollmentRequest.setExpiresAt(Instant.now(clock).plus(TTL));
        deviceEnrollmentRequest.setStatus(PENDING);

        return deviceEnrollmentRequestRepository.save(deviceEnrollmentRequest);
    }

    public Collection<DeviceEnrollmentRequest> getPendingRequests(User user) {
        return deviceEnrollmentRequestRepository.findAccessibleVolumes(user.getId(), PENDING);
    }

    public void enroll(DeviceEnrollmentRequest deviceEnrollmentRequest, byte[] encryptedVolumeKey) {
        deviceEnrollmentRequest.setStatus(COMPLETED);
        deviceEnrollmentRequestRepository.save(deviceEnrollmentRequest);
        volumeKeyEnvelopeService.createVolumeKeyEnvelope(
                deviceEnrollmentRequest.getVolume(),
                encryptedVolumeKey,
                deviceEnrollmentRequest.getDevice(),
                null
        );
    }

}
