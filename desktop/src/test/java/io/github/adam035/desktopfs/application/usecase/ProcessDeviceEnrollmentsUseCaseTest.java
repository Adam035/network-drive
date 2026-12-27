package io.github.adam035.desktopfs.application.usecase;

import io.github.adam035.desktopfs.application.auth.AuthSession;
import io.github.adam035.desktopfs.application.dto.VolumeKeyRewrapTask;
import io.github.adam035.desktopfs.application.port.AsymmetricEncryptionPort;
import io.github.adam035.desktopfs.application.port.AuthTokenPort;
import io.github.adam035.desktopfs.application.port.DeviceEnrollmentPort;
import io.github.adam035.desktopfs.application.port.SecureStorePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProcessDeviceEnrollmentsUseCaseTest {

    private AuthSession session;

    private AuthTokenPort tokens;

    private SecureStorePort store;

    private DeviceEnrollmentPort enrollments;

    private AsymmetricEncryptionPort encryption;

    private ProcessDeviceEnrollmentsUseCase useCase;

    @BeforeEach
    void setUp() {
        session = mock(AuthSession.class);
        tokens = mock(AuthTokenPort.class);
        store = mock(SecureStorePort.class);
        enrollments = mock(DeviceEnrollmentPort.class);
        encryption = mock(AsymmetricEncryptionPort.class);
        useCase = new ProcessDeviceEnrollmentsUseCase(session, tokens, store, enrollments, encryption);
    }

    @Test
    void shouldSkipEnrollmentWhenLocalDeviceKeyIsMissing() {
        useCase.processPendingDeviceEnrollments();

        verify(enrollments, never()).getPendingDeviceEnrollments("device-1");
    }

    @Test
    void shouldRewrapVolumeKeyAndErasePrivateKey() {
        byte[] privateKey = {1, 2};
        byte[] publicKey = {3, 4};
        byte[] encryptedOld = {5};
        byte[] encryptedNew = {6};
        byte[] volumeKey = new byte[32];
        volumeKey[0] = 7;
        when(store.get("device-id")).thenReturn(Optional.of("device-1".getBytes(StandardCharsets.UTF_8)));
        when(store.get("device-private-key")).thenReturn(Optional.of(privateKey));
        when(session.getRefreshToken()).thenReturn(Optional.of("refresh"));
        when(enrollments.getPendingDeviceEnrollments("device-1"))
                .thenReturn(List.of(new VolumeKeyRewrapTask("request-1", publicKey, encryptedOld)));
        when(encryption.decrypt(encryptedOld, privateKey)).thenReturn(volumeKey);
        when(encryption.encrypt(volumeKey, publicKey)).thenReturn(encryptedNew);

        useCase.processPendingDeviceEnrollments();

        verify(tokens).rotateAuthTokens("refresh");
        verify(enrollments).completeDeviceEnrollment("device-1", "request-1", encryptedNew);
        assertArrayEquals(new byte[2], privateKey);
        assertArrayEquals(new byte[32], volumeKey);
    }

}
