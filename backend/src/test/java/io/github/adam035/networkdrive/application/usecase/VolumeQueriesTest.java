package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.VolumeResult;
import io.github.adam035.networkdrive.application.exception.UnauthorizedException;
import io.github.adam035.networkdrive.application.mapper.VolumeResultMapper;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.domain.model.Access;
import io.github.adam035.networkdrive.domain.model.Device;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.model.VolumeKeyEnvelope;
import io.github.adam035.networkdrive.domain.repository.DeviceRepository;
import io.github.adam035.networkdrive.domain.repository.DirectoryRepository;
import io.github.adam035.networkdrive.domain.service.AccessService;
import io.github.adam035.networkdrive.domain.service.VolumeKeyEnvelopeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class VolumeQueriesTest {

    private AuthUserExtractorPort extractor;

    private DirectoryRepository directories;

    private AccessService access;

    private User user;

    private Directory volume;

    @BeforeEach
    void setUp() {
        extractor = mock(AuthUserExtractorPort.class);
        directories = mock(DirectoryRepository.class);
        access = mock(AccessService.class);
        user = new User();
        user.setId("user-1");
        volume = new Directory();
        volume.setId("volume-1");
        volume.setOwner(user);
        when(extractor.extractUser()).thenReturn(Optional.of(user));
        when(directories.findByPath("/alice")).thenReturn(Optional.of(volume));
    }

    @Test
    void shouldReturnVolumeOnlyWhenUserHasAccess() {
        VolumeResultMapper mapper = mock(VolumeResultMapper.class);
        VolumeResult expected = mock(VolumeResult.class);
        when(access.canAccess(volume, user)).thenReturn(true);
        when(mapper.mapToVolumeResult(volume, user.getAccountTier())).thenReturn(expected);

        assertSame(expected,
                new GetVolumeUseCase(extractor, directories, access, mapper).getVolume("alice"));
    }

    @Test
    void shouldRejectVolumeLookupWithoutAccess() {
        assertThrows(UnauthorizedException.class,
                () -> new GetVolumeUseCase(extractor, directories, access,
                        mock(VolumeResultMapper.class)).getVolume("alice"));
    }

    @Test
    void shouldListRecipientsWithoutOwner() {
        User recipient = new User();
        recipient.setId("recipient-1");
        recipient.setUsername("bob");
        Access ownerAccess = new Access();
        ownerAccess.setUser(user);
        Access recipientAccess = new Access();
        recipientAccess.setUser(recipient);
        when(access.getAllAccesses(volume)).thenReturn(List.of(ownerAccess, recipientAccess));

        var result = new GetVolumeAccessesUseCase(extractor, directories, access)
                .getVolumeAccesses("alice");

        assertEquals(1, result.size());
        assertEquals("recipient-1", result.iterator().next().userId());
    }

    @Test
    void shouldReturnEncryptedVolumeKeyOnlyForCurrentUsersDevice() {
        DeviceRepository devices = mock(DeviceRepository.class);
        VolumeKeyEnvelopeService envelopes = mock(VolumeKeyEnvelopeService.class);
        Device device = new Device();
        device.setId("device-1");
        device.setUser(user);
        VolumeKeyEnvelope envelope = new VolumeKeyEnvelope();
        envelope.setEncryptedKey(new byte[]{1, 2});
        when(access.canAccess(volume, user)).thenReturn(true);
        when(devices.findById("device-1")).thenReturn(Optional.of(device));
        when(envelopes.findActiveForDevice(volume, device)).thenReturn(Optional.of(envelope));

        var result = new GetVolumeKeyEnvelopeUseCase(extractor, directories, devices, access, envelopes)
                .getVolumeKeyEnvelope("alice", "device-1");

        assertEquals("AQI=", result.encryptedKey());
    }

}
