package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.exception.UnauthorizedException;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.DirectoryRepository;
import io.github.adam035.networkdrive.domain.repository.UserRepository;
import io.github.adam035.networkdrive.domain.service.AccessService;
import io.github.adam035.networkdrive.domain.service.DeviceService;
import io.github.adam035.networkdrive.domain.service.DirectoryService;
import io.github.adam035.networkdrive.domain.service.VolumeKeyEnvelopeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RevokeVolumeAccessUseCaseTest {

    private AuthUserExtractorPort userExtractor;

    private DirectoryRepository directories;

    private UserRepository users;

    private DirectoryService directoryService;

    private AccessService accessService;

    private DeviceService deviceService;

    private VolumeKeyEnvelopeService envelopes;

    private RevokeVolumeAccessUseCase useCase;

    private Directory volume;

    @BeforeEach
    void setUp() {
        userExtractor = mock(AuthUserExtractorPort.class);
        directories = mock(DirectoryRepository.class);
        users = mock(UserRepository.class);
        directoryService = mock(DirectoryService.class);
        accessService = mock(AccessService.class);
        deviceService = mock(DeviceService.class);
        envelopes = mock(VolumeKeyEnvelopeService.class);
        useCase = new RevokeVolumeAccessUseCase(userExtractor, directories, users,
                directoryService, accessService, deviceService, envelopes);
        User owner = new User();
        owner.setId("owner-1");
        volume = new Directory();
        volume.setId("volume-1");
        volume.setOwner(owner);
        when(directories.findByPath("/alice")).thenReturn(Optional.of(volume));
        when(directoryService.isVolume(volume)).thenReturn(true);
    }

    @ParameterizedTest
    @CsvSource({"owner-1", "recipient-1"})
    void shouldRevokeAccessForOwnerOrRecipient(String actorId) {
        User actor = new User();
        actor.setId(actorId);
        User recipient = new User();
        recipient.setId("recipient-1");
        when(userExtractor.extractUser()).thenReturn(Optional.of(actor));
        when(users.findById("recipient-1")).thenReturn(Optional.of(recipient));

        useCase.revokeVolumeAccess("alice", "recipient-1");

        verify(deviceService).cancelPendingEnrollments(recipient, volume);
        verify(envelopes).retireActiveForUser(recipient, volume);
        verify(accessService).revokeAccess(recipient, volume);
    }

    @Test
    void shouldRejectRevocationByUnrelatedUser() {
        User stranger = new User();
        stranger.setId("stranger-1");
        when(userExtractor.extractUser()).thenReturn(Optional.of(stranger));

        assertThrows(UnauthorizedException.class,
                () -> useCase.revokeVolumeAccess("alice", "recipient-1"));

        verify(accessService, never()).revokeAccess(org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any());
    }

    @Test
    void shouldRejectRevokingOwnerAccess() {
        when(userExtractor.extractUser()).thenReturn(Optional.of(volume.getOwner()));

        assertThrows(IllegalArgumentException.class,
                () -> useCase.revokeVolumeAccess("alice", "owner-1"));
    }

}
