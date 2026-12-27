package io.github.adam035.desktopfs.application.service;

import io.github.adam035.desktopfs.application.port.AsymmetricEncryptionPort;
import io.github.adam035.desktopfs.application.port.SecureStorePort;
import io.github.adam035.desktopfs.application.port.VolumeKeyPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class VolumeKeyServiceTest {

    private SecureStorePort store;

    private VolumeKeyPort volumeKeys;

    private AsymmetricEncryptionPort encryption;

    private VolumeKeyService service;

    @BeforeEach
    void setUp() {
        store = mock(SecureStorePort.class);
        volumeKeys = mock(VolumeKeyPort.class);
        encryption = mock(AsymmetricEncryptionPort.class);
        service = new VolumeKeyService(store, volumeKeys, encryption);
    }

    @Test
    void shouldDecryptVolumeKeyForCurrentDeviceAndErasePrivateKey() {
        byte[] privateKey = {1, 2, 3};
        byte[] encrypted = {4, 5};
        byte[] volumeKey = new byte[32];
        when(store.get("device-id")).thenReturn(Optional.of("device-1".getBytes(StandardCharsets.UTF_8)));
        when(store.get("device-private-key")).thenReturn(Optional.of(privateKey));
        when(volumeKeys.getEncryptedVolumeKey("alice", "device-1")).thenReturn(encrypted);
        when(encryption.decrypt(encrypted, privateKey)).thenReturn(volumeKey);

        assertArrayEquals(volumeKey, service.getVolumeKey("alice"));
        assertArrayEquals(new byte[3], privateKey);
    }

    @ParameterizedTest
    @CsvSource({"0", "16", "31", "33"})
    void shouldRejectVolumeKeyWithIncorrectLength(int length) {
        byte[] privateKey = {1};
        byte[] decrypted = new byte[length];
        Arrays.fill(decrypted, (byte) 7);
        when(store.get("device-id")).thenReturn(Optional.of("device-1".getBytes(StandardCharsets.UTF_8)));
        when(store.get("device-private-key")).thenReturn(Optional.of(privateKey));
        when(volumeKeys.getEncryptedVolumeKey("alice", "device-1")).thenReturn(new byte[]{2});
        when(encryption.decrypt(new byte[]{2}, privateKey)).thenReturn(decrypted);

        assertThrows(IllegalStateException.class, () -> service.getVolumeKey("alice"));

        assertArrayEquals(new byte[length], decrypted);
        assertArrayEquals(new byte[1], privateKey);
    }

}
