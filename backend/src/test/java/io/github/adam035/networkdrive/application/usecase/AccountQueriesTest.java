package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.exception.UnauthorizedException;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.domain.model.Access;
import io.github.adam035.networkdrive.domain.model.Credential;
import io.github.adam035.networkdrive.domain.model.Device;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.CredentialRepository;
import io.github.adam035.networkdrive.domain.repository.UserRepository;
import io.github.adam035.networkdrive.domain.service.AccessService;
import io.github.adam035.networkdrive.domain.service.DeviceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AccountQueriesTest {

    private AuthUserExtractorPort extractor;

    private User user;

    @BeforeEach
    void setUp() {
        extractor = mock(AuthUserExtractorPort.class);
        user = new User();
        user.setId("user-1");
        when(extractor.extractUser()).thenReturn(Optional.of(user));
    }

    @ParameterizedTest
    @CsvSource({"user-1, true", "user-2, false"})
    void shouldReturnUserDetailsOnlyToThatUser(String requestedId, boolean allowed) {
        UserRepository repository = mock(UserRepository.class);
        when(repository.findById("user-1")).thenReturn(Optional.of(user));
        GetUserDetailsUseCase useCase = new GetUserDetailsUseCase(repository, extractor);

        if (allowed) {
            assertSame(user, useCase.getUserDetails(requestedId));
        } else {
            assertThrows(UnauthorizedException.class, () -> useCase.getUserDetails(requestedId));
        }
    }

    @Test
    void shouldMapCurrentUserCredentials() {
        CredentialRepository repository = mock(CredentialRepository.class);
        Credential credential = new Credential();
        credential.setId("credential-1");
        credential.setCreatedAt(Instant.parse("2026-01-01T00:00:00Z"));
        when(repository.findByUserId("user-1")).thenReturn(List.of(credential));

        var result = new GetUserCredentialsUseCase(extractor, repository).getUserCredentials();

        assertEquals(1, result.size());
        assertEquals("credential-1", result.iterator().next().id());
        assertEquals(credential.getCreatedAt(), result.iterator().next().createdAt());
    }

    @Test
    void shouldMapCurrentUserDevices() {
        DeviceService service = mock(DeviceService.class);
        Device device = new Device();
        device.setId("device-1");
        device.setCreatedAt(Instant.parse("2026-01-01T00:00:00Z"));
        when(service.getDevices(user)).thenReturn(List.of(device));

        var result = new GetUserDevicesUseCase(extractor, service).getUserDevices();

        assertEquals(1, result.size());
        assertEquals("device-1", result.iterator().next().id());
        assertEquals(device.getCreatedAt(), result.iterator().next().createdAt());
    }

    @ParameterizedTest
    @CsvSource({"user-1, true", "user-2, false"})
    void shouldDistinguishOwnedAndSharedAccessibleVolumes(String ownerId, boolean owned) {
        AccessService service = mock(AccessService.class);
        User owner = new User();
        owner.setId(ownerId);
        owner.setUsername("alice");
        Directory volume = new Directory();
        volume.setName("docs");
        volume.setOwner(owner);
        Access access = new Access();
        access.setVolume(volume);
        when(service.getAllAccesses(user)).thenReturn(List.of(access));

        var result = new GetAccessibleVolumesUseCase(extractor, service).getAccessibleVolumes();

        assertEquals(1, result.size());
        assertEquals("docs", result.iterator().next().volumeLabel());
        assertEquals(owned, result.iterator().next().owner());
    }

    @Test
    void shouldReturnUniqueAccessibleVolumeLabels() {
        AccessService service = mock(AccessService.class);
        Directory first = new Directory();
        first.setName("docs");
        Directory second = new Directory();
        second.setName("docs");
        Access firstAccess = new Access();
        firstAccess.setVolume(first);
        Access secondAccess = new Access();
        secondAccess.setVolume(second);
        when(service.getAllAccesses(user)).thenReturn(List.of(firstAccess, secondAccess));

        assertEquals(Set.of("docs"),
                new GetAvailableVolumeLabelsUseCase(extractor, service).getAvailableVolumeLabels());
    }

}
