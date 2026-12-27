package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.exception.UnauthorizedException;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.domain.model.Device;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.DirectoryRepository;
import io.github.adam035.networkdrive.domain.repository.UserRepository;
import io.github.adam035.networkdrive.domain.service.AccessService;
import io.github.adam035.networkdrive.domain.service.DeviceService;
import io.github.adam035.networkdrive.domain.service.DirectoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GrantVolumeAccessUseCaseTest {

    private AuthUserExtractorPort userExtractor;

    private DirectoryRepository directories;

    private UserRepository users;

    private DirectoryService directoryService;

    private AccessService accessService;

    private DeviceService deviceService;

    private GrantVolumeAccessUseCase useCase;

    private User owner;

    private Directory volume;

    @BeforeEach
    void setUp() {
        userExtractor = mock(AuthUserExtractorPort.class);
        directories = mock(DirectoryRepository.class);
        users = mock(UserRepository.class);
        directoryService = mock(DirectoryService.class);
        accessService = mock(AccessService.class);
        deviceService = mock(DeviceService.class);
        useCase = new GrantVolumeAccessUseCase(userExtractor, directories, users,
                directoryService, accessService, deviceService);
        owner = new User();
        owner.setId("owner-1");
        volume = new Directory();
        volume.setId("volume-1");
        volume.setOwner(owner);
        when(directories.findByPath("/alice")).thenReturn(Optional.of(volume));
        when(directoryService.isVolume(volume)).thenReturn(true);
    }

    @Test
    void shouldGrantAccessAndRequestEnrollmentForRecipientDevices() {
        User recipient = new User();
        recipient.setId("recipient-1");
        Device device = new Device();
        when(userExtractor.extractUser()).thenReturn(Optional.of(owner));
        when(users.findById("recipient-1")).thenReturn(Optional.of(recipient));
        when(deviceService.getDevices(recipient)).thenReturn(List.of(device));

        useCase.grantVolumeAccess("alice", "recipient-1");

        verify(accessService).grantAccess(recipient, volume);
        verify(deviceService).requestEnrollmentIfNeeded(device, volume);
    }

    @Test
    void shouldRejectGrantFromNonOwner() {
        User other = new User();
        other.setId("other-1");
        when(userExtractor.extractUser()).thenReturn(Optional.of(other));

        assertThrows(UnauthorizedException.class, () -> useCase.grantVolumeAccess("alice", "recipient-1"));

        verify(users, never()).findById("recipient-1");
    }

}
