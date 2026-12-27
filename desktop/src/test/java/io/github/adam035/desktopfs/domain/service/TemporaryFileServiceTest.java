package io.github.adam035.desktopfs.domain.service;

import io.github.adam035.desktopfs.domain.model.OpenFileState;
import io.github.adam035.desktopfs.domain.model.StorageResource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TemporaryFileServiceTest {

    @TempDir
    Path directory;

    @Test
    void shouldReadAndWriteOnlyRequestedFileRange() throws IOException {
        TemporaryFileService service = new TemporaryFileService();
        OpenFileState state = state();
        try (RandomAccessFile file = new RandomAccessFile(directory.resolve("content.tmp").toFile(), "rw")) {
            state.setTemporaryFile(file);
            service.write(state, 0, new byte[]{1, 2, 3, 4});

            assertArrayEquals(new byte[]{2, 3}, service.read(state, 1, 2));
            assertEquals(4, service.length(state));
            service.truncate(state);
            assertEquals(0, service.length(state));
        }
    }

    @ParameterizedTest
    @CsvSource({"-1, 1", "0, -1"})
    void shouldRejectNegativeReadRange(long offset, int length) {
        TemporaryFileService service = new TemporaryFileService();

        assertThrows(IllegalArgumentException.class, () -> service.read(state(), offset, length));
    }

    private OpenFileState state() {
        StorageResource resource = new StorageResource();
        resource.setSize(0L);
        return new OpenFileState("/alice/file.txt", resource);
    }

}
