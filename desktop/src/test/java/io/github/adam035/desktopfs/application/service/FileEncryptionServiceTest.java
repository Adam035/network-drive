package io.github.adam035.desktopfs.application.service;

import io.github.adam035.desktopfs.infrastructure.security.adapter.AesGcmEncryptionAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.security.SecureRandom;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FileEncryptionServiceTest {

    private FileEncryptionService service;

    private String fileId;

    @BeforeEach
    void setUp() {
        VolumeKeyService volumeKeys = mock(VolumeKeyService.class);
        when(volumeKeys.getVolumeKey("alice")).thenAnswer(invocation -> new byte[32]);
        service = new FileEncryptionService(new AesGcmEncryptionAdapter(), volumeKeys, new SecureRandom());
        fileId = UUID.randomUUID().toString();
    }

    @Test
    void shouldDecryptChunkWithMatchingFileAndIndex() {
        byte[] plaintext = "changed content".getBytes();
        byte[] payload = service.encryptChunk(plaintext, fileId, 2, "alice");

        assertArrayEquals(plaintext, service.decryptChunk(payload, fileId, 2, plaintext.length, "alice"));
    }

    @ParameterizedTest
    @CsvSource({"1, false", "2, true"})
    void shouldBindEncryptedChunkToItsIndex(long index, boolean tampered) {
        byte[] payload = service.encryptChunk(new byte[]{1, 2}, fileId, 1, "alice");

        if (tampered) {
            assertThrows(SecurityException.class,
                    () -> service.decryptChunk(payload, fileId, index, 2, "alice"));
        } else {
            assertArrayEquals(new byte[]{1, 2}, service.decryptChunk(payload, fileId, index, 2, "alice"));
        }
    }

    @Test
    void shouldRejectChunkWithIncorrectLength() {
        byte[] payload = service.encryptChunk(new byte[]{1, 2}, fileId, 0, "alice");

        assertThrows(IllegalStateException.class,
                () -> service.decryptChunk(payload, fileId, 0, 3, "alice"));
    }

}
