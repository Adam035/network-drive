package io.github.adam035.networkdrive.domain.service;

import io.github.adam035.networkdrive.domain.exception.DirectoryIsNotVolumeException;
import io.github.adam035.networkdrive.domain.model.Device;
import io.github.adam035.networkdrive.domain.model.DeviceEnrollmentRequest;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.DeviceEnrollmentRequestRepository;
import io.github.adam035.networkdrive.domain.repository.DeviceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Collection;

import static io.github.adam035.networkdrive.domain.model.DeviceEnrollmentRequest.Status.COMPLETED;
import static io.github.adam035.networkdrive.domain.model.DeviceEnrollmentRequest.Status.PENDING;

@Service
@RequiredArgsConstructor
public class DeviceService {

    private static final Duration TTL = Duration.ofHours(24);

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
        deviceEnrollmentRequest.setExpiresAt(clock.instant().plus(TTL));
        deviceEnrollmentRequest.setStatus(PENDING);

        return deviceEnrollmentRequestRepository.save(deviceEnrollmentRequest);
    }

    public void requestEnrollmentIfNeeded(Device device, Directory volume) {
        if (volumeKeyEnvelopeService.findActiveForDevice(volume, device).isPresent()) {
            return;
        }

        deviceEnrollmentRequestRepository.findPendingForDeviceAndVolume(device.getId(), volume.getId())
                .ifPresentOrElse(request -> {
                    if (!request.getExpiresAt().isAfter(clock.instant())) {
                        request.setExpiresAt(clock.instant().plus(TTL));
                        deviceEnrollmentRequestRepository.save(request);
                    }
                }, () -> createDeviceEnrollmentRequest(device, volume));
    }

    public Collection<Device> getDevices(User user) {
        return deviceRepository.findAllByUserId(user.getId());
    }

    public void cancelPendingEnrollments(User user, Directory volume) {
        deviceEnrollmentRequestRepository.cancelPendingForUser(user.getId(), volume.getId());
    }

    public Collection<DeviceEnrollmentRequest> getPendingRequests(User user) {
        Instant now = clock.instant();
        return deviceEnrollmentRequestRepository.findAccessibleVolumes(user.getId(), PENDING).stream()
                .map(request -> {
                    if (!request.getExpiresAt().isAfter(now)) {
                        request.setExpiresAt(now.plus(TTL));
                        return deviceEnrollmentRequestRepository.save(request);
                    }
                    return request;
                })
                .toList();
    }

    public void enroll(DeviceEnrollmentRequest deviceEnrollmentRequest, byte[] encryptedVolumeKey) {
        if (deviceEnrollmentRequest.getStatus() != PENDING
                || !deviceEnrollmentRequest.getExpiresAt().isAfter(clock.instant())) {
            throw new IllegalStateException("Device enrollment request is not pending or has expired");
        }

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
