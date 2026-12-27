package io.github.adam035.desktopfs.application.usecase;

import io.github.adam035.desktopfs.application.auth.AuthSession;
import io.github.adam035.desktopfs.application.port.AuthTokenPort;
import io.github.adam035.desktopfs.application.port.DeviceRegistrationPort;
import io.github.adam035.desktopfs.application.port.MountPort;
import io.github.adam035.desktopfs.application.port.OAuth2Port;
import io.github.adam035.desktopfs.application.port.SecureStorePort;
import io.github.adam035.desktopfs.application.port.VolumePort;
import io.github.adam035.desktopfs.domain.service.VolumeService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.ApplicationArguments;
import org.springframework.context.ConfigurableApplicationContext;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StartApplicationUseCaseTest {

    @Test
    void shouldRefreshSessionRegisterMissingDeviceAndMountAccessibleVolume() {
        ConfigurableApplicationContext context = mock(ConfigurableApplicationContext.class);
        ApplicationArguments arguments = mock(ApplicationArguments.class);
        AuthSession session = mock(AuthSession.class);
        SecureStorePort store = mock(SecureStorePort.class);
        AuthTokenPort tokens = mock(AuthTokenPort.class);
        OAuth2Port oauth = mock(OAuth2Port.class);
        MountPort mount = mock(MountPort.class);
        VolumePort volumes = mock(VolumePort.class);
        VolumeService volumeService = mock(VolumeService.class);
        DeviceRegistrationPort registration = mock(DeviceRegistrationPort.class);
        when(arguments.getNonOptionArgs()).thenReturn(List.of());
        when(session.getRefreshToken()).thenReturn(Optional.of("refresh"));
        when(store.get("device-id")).thenReturn(Optional.empty());
        when(volumes.getAvailableVolumeLabels()).thenReturn(Set.of("alice"));
        when(volumeService.chooseVolumePath()).thenReturn(Path.of("Z:"));

        new StartApplicationUseCase(context, arguments, session, store, tokens, oauth,
                mount, volumes, volumeService, registration).startApplication();

        verify(tokens).rotateAuthTokens("refresh");
        verify(registration).registerDevice();
        verify(mount).mountVolume("alice", Path.of("Z:"));
        verify(oauth, never()).authorize();
    }

}
