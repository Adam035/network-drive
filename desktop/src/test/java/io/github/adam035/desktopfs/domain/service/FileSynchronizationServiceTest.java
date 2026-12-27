package io.github.adam035.desktopfs.domain.service;

import io.github.adam035.desktopfs.application.usecase.UploadFileUseCase;
import io.github.adam035.desktopfs.domain.model.OpenFileState;
import io.github.adam035.desktopfs.domain.model.StorageResource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FileSynchronizationServiceTest {

    private TemporaryFileService temporaryFiles;

    private UploadFileUseCase uploads;

    private FileSynchronizationService service;

    private OpenFileState state;

    @BeforeEach
    void setUp() {
        temporaryFiles = mock(TemporaryFileService.class);
        uploads = mock(UploadFileUseCase.class);
        service = new FileSynchronizationService(temporaryFiles, uploads);
        StorageResource resource = new StorageResource();
        resource.setId("file-1");
        resource.setSize(3L);
        resource.setRevision(1L);
        state = new OpenFileState("/alice/file.txt", resource);
        state.setSynchronized(false);
        state.getDirtyChunks().add(0L);
    }

    @Test
    void shouldUploadOnlyDirtyChunkAndAdvanceRevision() throws IOException {
        byte[] plaintext = {1, 2, 3};
        when(temporaryFiles.length(state)).thenReturn(3L);
        when(temporaryFiles.read(state, 0, 3)).thenReturn(plaintext);
        when(uploads.uploadChunk("file-1", 0, plaintext, "alice")).thenReturn("chunk-2");
        StorageResource committed = new StorageResource();
        committed.setRevision(2L);
        when(uploads.commitChunks("file-1", 3, 1L, Map.of(0L, "chunk-2"))).thenReturn(committed);

        service.synchronize(state, "alice");

        assertTrue(state.isSynchronized());
        assertTrue(state.getDirtyChunks().isEmpty());
        assertEquals(2L, state.getRevision());
        verify(uploads).uploadChunk("file-1", 0, plaintext, "alice");
    }

    @Test
    void shouldRejectLocalFileSizeThatDiffersFromMetadata() throws IOException {
        when(temporaryFiles.length(state)).thenReturn(4L);

        assertThrows(IOException.class, () -> service.synchronize(state, "alice"));
    }

}
