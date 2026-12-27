package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.CommitFileChunksCommand;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.application.port.StoragePort;
import io.github.adam035.networkdrive.domain.model.File;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.FileRepository;
import io.github.adam035.networkdrive.domain.service.AccessService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.dao.OptimisticLockingFailureException;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FileChunksUseCasesTest {

    private AuthUserExtractorPort extractor;

    private AccessService access;

    private FileRepository files;

    private StoragePort storage;

    private User user;

    private File file;

    @BeforeEach
    void setUp() {
        extractor = mock(AuthUserExtractorPort.class);
        access = mock(AccessService.class);
        files = mock(FileRepository.class);
        storage = mock(StoragePort.class);
        user = new User();
        user.setId("user-1");
        file = new File();
        file.setId("file-1");
        file.setStorageKey("files/file-1");
        file.setSize(3L);
        file.setRevision(1L);
        file.setChunkKeys(Map.of(0L, "files/file-1/chunk-1"));
        when(extractor.extractUser()).thenReturn(Optional.of(user));
        when(files.findById("file-1")).thenReturn(Optional.of(file));
        when(access.canAccess(file, user)).thenReturn(true);
    }

    @ParameterizedTest
    @CsvSource({"-1", "1"})
    void shouldRejectChunkIndexOutsideFile(long index) {
        DownloadFileUseCase useCase = new DownloadFileUseCase(extractor, access, files, storage);

        assertThrows(IllegalArgumentException.class,
                () -> useCase.downloadFileChunk("file-1", index, 1L));
    }

    @Test
    void shouldReturnEncryptedChunkForExpectedRevision() {
        byte[] encrypted = new byte[31];
        when(storage.downloadChunk("files/file-1/chunk-1")).thenReturn(encrypted);

        assertArrayEquals(encrypted,
                new DownloadFileUseCase(extractor, access, files, storage)
                        .downloadFileChunk("file-1", 0, 1L));
    }

    @Test
    void shouldRejectDownloadWhenFileRevisionChanged() {
        assertThrows(OptimisticLockingFailureException.class,
                () -> new DownloadFileUseCase(extractor, access, files, storage)
                        .downloadFileChunk("file-1", 0, 2L));

        verify(storage, never()).downloadChunk(any());
    }

    @ParameterizedTest
    @CsvSource({"-1, 28", "0, 27", "0, 1048605"})
    void shouldRejectInvalidUploadedChunk(long index, int encryptedLength) {
        UploadFileUseCase useCase = new UploadFileUseCase(files, null, null, extractor,
                access, null, storage);

        assertThrows(IllegalArgumentException.class,
                () -> useCase.uploadChunk("file-1", index, new byte[encryptedLength]));

        verify(storage, never()).uploadChunk(any(), any());
    }

    @Test
    void shouldRejectCommitWhenExpectedRevisionIsStale() {
        UploadFileUseCase useCase = new UploadFileUseCase(files, null, null, extractor,
                access, null, storage);

        assertThrows(OptimisticLockingFailureException.class,
                () -> useCase.commitChunks("file-1", new CommitFileChunksCommand(3, 2L, Map.of())));

        verify(files, never()).save(any());
    }

}
