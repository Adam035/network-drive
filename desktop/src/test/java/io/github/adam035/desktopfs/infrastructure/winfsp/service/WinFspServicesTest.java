package io.github.adam035.desktopfs.infrastructure.winfsp.service;

import com.github.jnrwinfspteam.jnrwinfsp.api.*;
import io.github.adam035.desktopfs.application.usecase.*;
import io.github.adam035.desktopfs.domain.model.OpenFileState;
import io.github.adam035.desktopfs.domain.model.StorageResource;
import io.github.adam035.desktopfs.domain.registry.OpenFileStateRegistry;
import io.github.adam035.desktopfs.domain.service.FileContentService;
import io.github.adam035.desktopfs.domain.service.FileSynchronizationService;
import io.github.adam035.desktopfs.domain.service.TemporaryFileService;
import io.github.adam035.desktopfs.infrastructure.winfsp.mapper.FileInfoMapper;
import jnr.ffi.Pointer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class WinFspServicesTest {

    private OpenFileStateRegistry registry;

    private FileInfoMapper mapper;

    private OpenContext context;

    private OpenFileState state;

    @BeforeEach
    void setUp() {
        registry = mock(OpenFileStateRegistry.class);
        mapper = mock(FileInfoMapper.class);
        context = mock(OpenContext.class);
        StorageResource resource = new StorageResource();
        resource.setId("file-1");
        resource.setSize(3L);
        state = new OpenFileState("\\file.txt", resource);
        when(context.getFileHandle()).thenReturn(1L);
        when(registry.require(1L)).thenReturn(state);
    }

    @Test
    void shouldReturnCachedResourceWhenOpeningByPath() throws NTStatusException {
        GetStorageResourceUseCase resources = mock(GetStorageResourceUseCase.class);
        when(registry.findByPath("\\file.txt")).thenReturn(Optional.of(state));

        assertSame(state.getStorageResource(),
                new OpenService(resources, registry, mapper).findStorageResource("\\file.txt", "alice").orElseThrow());

        verify(resources, never()).getStorageResource("\\file.txt", "alice");
    }

    @Test
    void shouldReturnZeroWhenReadingBeyondEndOfFile() throws NTStatusException {
        ReadService service = new ReadService(registry, mock(TemporaryFileService.class),
                mock(FileContentService.class), mock(DownloadFileUseCase.class));

        assertEquals(0, service.read(context, mock(Pointer.class), 3, 10, "alice"));
    }

    @Test
    void shouldReturnZeroWhenWritingNoBytes() throws NTStatusException {
        WriteService service = new WriteService(registry, mapper, mock(FileContentService.class),
                mock(TemporaryFileService.class));
        when(mapper.toFileInfo(state)).thenReturn(mock(FileInfo.class));

        assertEquals(0, service.write(context, mock(Pointer.class), 0, 0, false, false, "alice").getBytesTransferred());
    }

    @Test
    void shouldRenameResourceAndUpdateOpenPaths() throws NTStatusException {
        MoveStorageResourceUseCase moves = mock(MoveStorageResourceUseCase.class);

        new RenameService(registry, moves).rename(context, "\\old", "\\new", true, "alice");

        verify(moves).moveStorageResource("\\old", "\\new", true, "alice");
        verify(registry).renamePaths("\\old", "\\new");
    }

    @Test
    void shouldTruncateStagedFileOnOverwrite() throws Exception {
        TemporaryFileService temporaryFiles = mock(TemporaryFileService.class);

        new OverwriteService(registry, mapper, temporaryFiles)
                .overwrite(context, Set.of(), false, 512);

        verify(temporaryFiles).truncate(state);
        assertEquals(0L, state.getStorageResource().getSize());
        assertEquals(512, state.getAllocationSize());
    }

    @Test
    void shouldFlushEveryOpenFileWhenVolumeIsFlushed() throws NTStatusException, IOException {
        FileSynchronizationService synchronization = mock(FileSynchronizationService.class);
        when(registry.getOpenFileStates()).thenReturn(Map.of(1L, state));

        new FlushService(registry, mapper, synchronization).flush(null, "alice");

        verify(synchronization).synchronize(state, "alice");
    }

    @Test
    void shouldRejectCreateWithNegativeAllocation() {
        CreateService service = new CreateService(mock(CreateDirectoryUseCase.class),
                mock(UploadFileUseCase.class), mock(OpenService.class), registry, mapper);

        assertThrows(NTStatusException.class,
                () -> service.create("\\new", Set.of(), 1L, "alice", Set.of(), null, -1));
    }

    @Test
    void shouldCloseReleasedTemporaryFile() throws IOException {
        TemporaryFileService temporaryFiles = mock(TemporaryFileService.class);
        when(registry.release(1L)).thenReturn(state);

        new CloseService(registry, temporaryFiles).close(context);

        verify(temporaryFiles).close(state);
    }

    @Test
    void shouldDeleteMarkedFileOnCleanup() throws IOException {
        DeleteStorageResourceUseCase deletes = mock(DeleteStorageResourceUseCase.class);
        FileSynchronizationService synchronization = mock(FileSynchronizationService.class);

        new CleanupService(registry, deletes, synchronization)
                .cleanup(context, Set.of(CleanupFlags.DELETE), "alice");

        verify(deletes).deleteStorageResource("\\file.txt", "alice");
        verify(synchronization, never()).synchronize(state, "alice");
    }

    @Test
    void shouldReturnStoredSecurityDescriptor() throws NTStatusException {
        GetSecurityDescriptorUseCase security = mock(GetSecurityDescriptorUseCase.class);
        byte[] descriptor = {1, 2};
        when(security.getSecurityDescriptor("\\file.txt", "alice"))
                .thenReturn(Optional.of(descriptor));

        assertSame(descriptor,
                new SecurityService(registry, mock(OpenService.class), security,
                        mock(UpdateSecurityDescriptorUseCase.class)).getSecurity(context, "alice"));
    }

    @Test
    void shouldFindChildFileInfoByName() throws NTStatusException {
        OpenService opens = mock(OpenService.class);
        FileInfo expected = mock(FileInfo.class);
        when(opens.findFileInfo("\\file.txt\\child", "alice")).thenReturn(Optional.of(expected));

        assertSame(expected,
                new ReadDirectoryService(registry, mock(ReadDirectoryUseCase.class), mapper, opens)
                        .getDirInfoByName(context, "child", "alice"));
    }

}
