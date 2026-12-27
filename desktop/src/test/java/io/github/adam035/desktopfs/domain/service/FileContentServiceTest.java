package io.github.adam035.desktopfs.domain.service;

import io.github.adam035.desktopfs.application.usecase.DownloadFileUseCase;
import io.github.adam035.desktopfs.domain.model.OpenFileState;
import io.github.adam035.desktopfs.domain.model.StorageResource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FileContentServiceTest {

    private DownloadFileUseCase downloads;

    private TemporaryFileService temporaryFiles;

    private FileContentService service;

    private OpenFileState state;

    @BeforeEach
    void setUp() {
        downloads = mock(DownloadFileUseCase.class);
        temporaryFiles = mock(TemporaryFileService.class);
        service = new FileContentService(downloads, temporaryFiles);
        StorageResource resource = new StorageResource();
        resource.setId("file-1");
        resource.setSize(3L);
        state = new OpenFileState("/alice/file.txt", resource);
    }

    @ParameterizedTest
    @CsvSource({"-1, 1", "0, -1"})
    void shouldRejectInvalidFileRange(long offset, long length) {
        assertThrows(IllegalArgumentException.class,
                () -> service.ensureLoaded(state, offset, length, "alice"));
    }

    @Test
    void shouldDownloadOnlyRequestedChunkOnce() throws IOException {
        AtomicReference<byte[]> written = new AtomicReference<>();
        doAnswer(invocation -> {
            written.set(Arrays.copyOf((byte[]) invocation.getArgument(2), 3));
            return null;
        }).when(temporaryFiles).write(org.mockito.ArgumentMatchers.eq(state),
                org.mockito.ArgumentMatchers.eq(0L), org.mockito.ArgumentMatchers.any());
        when(downloads.downloadChunk(state.getStorageResource(), 0, 3, "alice"))
                .thenReturn(new byte[]{1, 2, 3});

        service.ensureLoaded(state, 0, 1, "alice");
        service.ensureLoaded(state, 0, 1, "alice");

        assertEquals(1, state.getLoadedChunks().size());
        verify(downloads, times(1)).downloadChunk(state.getStorageResource(), 0, 3, "alice");
        org.junit.jupiter.api.Assertions.assertArrayEquals(new byte[]{1, 2, 3}, written.get());
    }

}
