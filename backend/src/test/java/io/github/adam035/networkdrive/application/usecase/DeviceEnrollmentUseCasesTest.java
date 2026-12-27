package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.CompleteDeviceEnrollmentCommand;
import io.github.adam035.networkdrive.application.exception.UnauthorizedException;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.domain.model.Device;
import io.github.adam035.networkdrive.domain.model.DeviceEnrollmentRequest;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.model.VolumeKeyEnvelope;
import io.github.adam035.networkdrive.domain.repository.DeviceEnrollmentRequestRepository;
import io.github.adam035.networkdrive.domain.repository.DeviceRepository;
import io.github.adam035.networkdrive.domain.service.AccessService;
import io.github.adam035.networkdrive.domain.service.DeviceService;
import io.github.adam035.networkdrive.domain.service.DirectoryService;
import io.github.adam035.networkdrive.domain.service.VolumeKeyEnvelopeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static io.github.adam035.networkdrive.application.dto.DeviceEnrollmentResult.Status.COMPLETED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DeviceEnrollmentUseCasesTest {

    private AuthUserExtractorPort extractor;

    private DeviceRepository devices;

    private DeviceService deviceService;

    private VolumeKeyEnvelopeService envelopes;

    private User user;

    private Device source;

    private Device target;

    private Directory volume;

    private DeviceEnrollmentRequest request;

    @BeforeEach
    void setUp() {
        extractor = mock(AuthUserExtractorPort.class);
        devices = mock(DeviceRepository.class);
        deviceService = mock(DeviceService.class);
        envelopes = mock(VolumeKeyEnvelopeService.class);
        user = new User();
        user.setId("user-1");
        source = new Device();
        source.setId("source-1");
        source.setUser(user);
        target = new Device();
        target.setId("target-1");
        target.setUser(user);
        target.setPublicKey(new byte[]{1, 2});
        volume = new Directory();
        volume.setId("volume-1");
        request = new DeviceEnrollmentRequest();
        request.setId("request-1");
        request.setDevice(target);
        request.setVolume(volume);
        when(extractor.extractUser()).thenReturn(Optional.of(user));
        when(devices.findById("source-1")).thenReturn(Optional.of(source));
    }

    @Test
    void shouldReturnRewrapTaskOnlyForVolumeKeyHeldBySourceDevice() {
        VolumeKeyEnvelope envelope = new VolumeKeyEnvelope();
        envelope.setEncryptedKey(new byte[]{3, 4});
        when(deviceService.getPendingRequests(user)).thenReturn(List.of(request));
        when(envelopes.findActiveForDevice(volume, source)).thenReturn(Optional.of(envelope));

        var tasks = new GetDeviceEnrollmentsUseCase(extractor, devices, deviceService, envelopes)
                .getPendingDeviceEnrollments("source-1");

        assertEquals(1, tasks.size());
        assertEquals("request-1", tasks.iterator().next().requestId());
        assertEquals("AQI=", tasks.iterator().next().newDevicePublicKey());
        assertEquals("AwQ=", tasks.iterator().next().encryptedVolumeKey());
    }

    @Test
    void shouldRejectEnrollmentTaskLookupForAnotherUsersDevice() {
        User other = new User();
        other.setId("other-1");
        source.setUser(other);

        assertThrows(UnauthorizedException.class,
                () -> new GetDeviceEnrollmentsUseCase(extractor, devices, deviceService, envelopes)
                        .getPendingDeviceEnrollments("source-1"));
    }

    @Test
    void shouldCompleteEnrollmentWhenSourceAndTargetHaveAccess() {
        AccessService access = mock(AccessService.class);
        DirectoryService directories = mock(DirectoryService.class);
        DeviceEnrollmentRequestRepository requests = mock(DeviceEnrollmentRequestRepository.class);
        VolumeKeyEnvelope envelope = new VolumeKeyEnvelope();
        when(requests.findByIdForUpdate("request-1")).thenReturn(Optional.of(request));
        when(envelopes.findActiveForDevice(volume, source)).thenReturn(Optional.of(envelope));
        when(access.canAccess(volume, user)).thenReturn(true);
        when(directories.isVolume(volume)).thenReturn(true);
        byte[] encryptedKey = {5, 6};

        var result = new CompleteDeviceEnrollmentUseCase(extractor, access, directories, devices,
                envelopes, deviceService, requests).completeDeviceEnrollment("source-1",
                new CompleteDeviceEnrollmentCommand("request-1", encryptedKey));

        assertEquals(COMPLETED, result.status());
        verify(deviceService).enroll(request, encryptedKey);
    }

    @Test
    void shouldRejectCompletingEnrollmentFromTargetDevice() {
        AccessService access = mock(AccessService.class);
        DirectoryService directories = mock(DirectoryService.class);
        DeviceEnrollmentRequestRepository requests = mock(DeviceEnrollmentRequestRepository.class);
        when(requests.findByIdForUpdate("request-1")).thenReturn(Optional.of(request));
        when(devices.findById("target-1")).thenReturn(Optional.of(target));

        assertThrows(UnauthorizedException.class,
                () -> new CompleteDeviceEnrollmentUseCase(extractor, access, directories, devices,
                        envelopes, deviceService, requests).completeDeviceEnrollment("target-1",
                        new CompleteDeviceEnrollmentCommand("request-1", new byte[]{5})));

        verify(deviceService, never()).enroll(request, new byte[]{5});
    }

}
