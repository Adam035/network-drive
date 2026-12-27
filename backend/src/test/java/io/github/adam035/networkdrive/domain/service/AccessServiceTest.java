package io.github.adam035.networkdrive.domain.service;

import io.github.adam035.networkdrive.domain.model.Access;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.AccessRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AccessServiceTest {

    private AccessRepository repository;

    private DirectoryService directoryService;

    private AccessService service;

    @BeforeEach
    void setUp() {
        repository = mock(AccessRepository.class);
        directoryService = mock(DirectoryService.class);
        service = new AccessService(repository, directoryService);
    }

    @ParameterizedTest
    @CsvSource({"true, true", "false, false"})
    void shouldReportAccessToVolume(boolean exists, boolean expected) {
        User user = new User();
        user.setId("user-1");
        Directory volume = new Directory();
        volume.setId("volume-1");
        when(directoryService.getVolume(volume)).thenReturn(volume);
        when(repository.existsByUserIdAndVolumeId("user-1", "volume-1")).thenReturn(exists);

        assertEquals(expected, service.canAccess(volume, user));
    }

    @ParameterizedTest
    @CsvSource({"true", "false"})
    void shouldCreateAccessOnlyWhenMissing(boolean exists) {
        User user = new User();
        user.setId("user-1");
        Directory volume = new Directory();
        volume.setId("volume-1");
        when(repository.existsByUserIdAndVolumeId("user-1", "volume-1")).thenReturn(exists);

        service.grantAccess(user, volume);

        if (exists) {
            verify(repository, never()).save(org.mockito.ArgumentMatchers.any());
        } else {
            ArgumentCaptor<Access> captor = ArgumentCaptor.forClass(Access.class);
            verify(repository).save(captor.capture());
            assertSame(user, captor.getValue().getUser());
            assertSame(volume, captor.getValue().getVolume());
        }
    }

}
