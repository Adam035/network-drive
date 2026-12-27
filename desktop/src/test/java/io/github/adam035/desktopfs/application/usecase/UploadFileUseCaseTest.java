package io.github.adam035.desktopfs.application.usecase;

import io.github.adam035.desktopfs.application.port.FilePort;
import io.github.adam035.desktopfs.application.port.PathPort;
import io.github.adam035.desktopfs.application.service.FileEncryptionService;
import io.github.adam035.desktopfs.domain.model.StorageResource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UploadFileUseCaseTest {

    private FilePort files;

    private PathPort paths;

    private FileEncryptionService encryption;

    private UploadFileUseCase useCase;

    @BeforeEach
    void setUp() {
        files = mock(FilePort.class);
        paths = mock(PathPort.class);
        encryption = mock(FileEncryptionService.class);
        useCase = new UploadFileUseCase(files, paths, encryption);
    }

    @Test
    void shouldEncryptChunkBeforeUploadingIt() {
        byte[] plaintext = {1, 2};
        byte[] encrypted = {3, 4};
        when(encryption.encryptChunk(plaintext, "file-1", 0, "alice")).thenReturn(encrypted);
        when(files.uploadChunk("file-1", 0, encrypted)).thenReturn("chunk-1");

        assertEquals("chunk-1", useCase.uploadChunk("file-1", 0, plaintext, "alice"));

        verify(files).uploadChunk("file-1", 0, encrypted);
    }

    @Test
    void shouldCommitOnlySpecifiedChunkKeys() {
        StorageResource committed = new StorageResource();
        Map<Long, String> replacements = Map.of(2L, "chunk-2");
        when(files.commitChunks("file-1", 3, 1L, replacements)).thenReturn(committed);

        assertSame(committed, useCase.commitChunks("file-1", 3, 1L, replacements));
    }

}
