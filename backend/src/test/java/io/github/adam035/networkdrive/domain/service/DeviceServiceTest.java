package io.github.adam035.networkdrive.domain.service;

import io.github.adam035.networkdrive.domain.model.Device;
import io.github.adam035.networkdrive.domain.model.DeviceEnrollmentRequest;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.repository.DeviceEnrollmentRequestRepository;
import io.github.adam035.networkdrive.domain.repository.DeviceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static io.github.adam035.networkdrive.domain.model.DeviceEnrollmentRequest.Status.COMPLETED;
import static io.github.adam035.networkdrive.domain.model.DeviceEnrollmentRequest.Status.PENDING;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DeviceServiceTest {

    private DeviceEnrollmentRequestRepository requestRepository;

    private DirectoryService directoryService;

    private VolumeKeyEnvelopeService envelopeService;

    private DeviceService service;

    private final Instant now = Instant.parse("2026-01-01T00:00:00Z");

    @BeforeEach
    void setUp() {
        requestRepository = mock(DeviceEnrollmentRequestRepository.class);
        directoryService = mock(DirectoryService.class);
        envelopeService = mock(VolumeKeyEnvelopeService.class);
        service = new DeviceService(Clock.fixed(now, ZoneOffset.UTC),
                mock(DeviceRepository.class), requestRepository, directoryService, envelopeService);
    }

    @ParameterizedTest
    @CsvSource({"PENDING, 1, true", "PENDING, -1, false", "COMPLETED, 1, false"})
    void shouldCompleteOnlyPendingUnexpiredEnrollment(String status, long hoursUntilExpiry, boolean valid) {
        DeviceEnrollmentRequest request = new DeviceEnrollmentRequest();
        request.setStatus(DeviceEnrollmentRequest.Status.valueOf(status));
        request.setExpiresAt(now.plusSeconds(hoursUntilExpiry * 3600));
        request.setVolume(new Directory());
        request.setDevice(new Device());
        byte[] encryptedKey = {1, 2, 3};

        if (valid) {
            service.enroll(request, encryptedKey);
            assertEquals(COMPLETED, request.getStatus());
            verify(requestRepository).save(request);
            verify(envelopeService).createVolumeKeyEnvelope(request.getVolume(), encryptedKey,
                    request.getDevice(), null);
        } else {
            assertThrows(IllegalStateException.class, () -> service.enroll(request, encryptedKey));
            verify(requestRepository, never()).save(any());
        }
    }

    @Test
    void shouldRenewExpiredPendingEnrollmentRequest() {
        Device device = new Device();
        device.setId("device-1");
        Directory volume = new Directory();
        volume.setId("volume-1");
        DeviceEnrollmentRequest request = new DeviceEnrollmentRequest();
        request.setExpiresAt(now.minusSeconds(1));
        when(envelopeService.findActiveForDevice(volume, device)).thenReturn(Optional.empty());
        when(requestRepository.findPendingForDeviceAndVolume("device-1", "volume-1"))
                .thenReturn(Optional.of(request));

        service.requestEnrollmentIfNeeded(device, volume);

        assertEquals(now.plusSeconds(24 * 3600), request.getExpiresAt());
        verify(requestRepository).save(request);
    }

}
