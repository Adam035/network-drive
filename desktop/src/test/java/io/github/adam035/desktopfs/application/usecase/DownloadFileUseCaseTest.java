package io.github.adam035.desktopfs.application.usecase;

import io.github.adam035.desktopfs.application.port.FilePort;
import io.github.adam035.desktopfs.application.service.FileEncryptionService;
import io.github.adam035.desktopfs.domain.model.StorageResource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DownloadFileUseCaseTest {

    private FilePort files;

    private FileEncryptionService encryption;

    private DownloadFileUseCase useCase;

    private StorageResource file;

    @BeforeEach
    void setUp() {
        files = mock(FilePort.class);
        encryption = mock(FileEncryptionService.class);
        useCase = new DownloadFileUseCase(files, encryption);
        file = new StorageResource();
        file.setId("file-1");
        file.setSize(3L);
        file.setRevision(1L);
    }

    @ParameterizedTest
    @CsvSource({"-1, 1", "0, -1"})
    void shouldRejectInvalidDownloadRange(long offset, int length) {
        assertThrows(IllegalArgumentException.class,
                () -> useCase.downloadFile(file, offset, length, "alice"));
    }

    @Test
    void shouldReturnOnlyRequestedPlaintextRange() {
        byte[] encrypted = new byte[31];
        when(files.downloadChunk("file-1", 0, 1L)).thenReturn(encrypted);
        when(encryption.decryptChunk(encrypted, "file-1", 0, 3, "alice"))
                .thenReturn(new byte[]{1, 2, 3});

        assertArrayEquals(new byte[]{2, 3}, useCase.downloadFile(file, 1, 2, "alice"));

        verify(files).downloadChunk("file-1", 0, 1L);
    }

    @Test
    void shouldRejectChunkBeyondCommittedSize() {
        assertThrows(IllegalArgumentException.class,
                () -> useCase.downloadChunk(file, 1, 3, "alice"));
    }

}
