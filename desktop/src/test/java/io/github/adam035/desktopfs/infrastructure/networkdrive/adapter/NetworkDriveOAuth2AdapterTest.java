package io.github.adam035.desktopfs.infrastructure.networkdrive.adapter;

import io.github.adam035.desktopfs.application.port.SecureStorePort;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.awt.Desktop;
import java.security.MessageDigest;
import java.security.SecureRandom;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

class NetworkDriveOAuth2AdapterTest {

    @Test
    void shouldRejectAuthorizationWhenDesktopBrowsingIsUnavailable() throws Exception {
        SecureStorePort store = mock(SecureStorePort.class);
        NetworkDriveOAuth2Adapter adapter = new NetworkDriveOAuth2Adapter(
                new SecureRandom(), MessageDigest.getInstance("SHA-256"), store, "http://localhost/login");

        try (MockedStatic<Desktop> desktop = mockStatic(Desktop.class)) {
            desktop.when(Desktop::isDesktopSupported).thenReturn(false);

            assertThrows(UnsupportedOperationException.class, adapter::authorize);
        }
    }

}
