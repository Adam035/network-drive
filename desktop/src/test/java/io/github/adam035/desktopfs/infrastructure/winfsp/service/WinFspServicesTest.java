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
import org.mockito.MockedStatic;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.doThrow;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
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
                mock(TemporaryFileService.class), mock(FileSynchronizationService.class));
        when(mapper.toFileInfo(state)).thenReturn(mock(FileInfo.class));

        assertEquals(0, service.write(context, mock(Pointer.class), 0, 0, false, false, "alice").getBytesTransferred());
    }

    @Test
    void shouldSynchronizeBeforeAcknowledgingWrite() throws NTStatusException, IOException {
        FileSynchronizationService synchronization = mock(FileSynchronizationService.class);
        WriteService service = new WriteService(registry, mapper, mock(FileContentService.class),
                mock(TemporaryFileService.class), synchronization);
        when(mapper.toFileInfo(state)).thenReturn(mock(FileInfo.class));

        assertEquals(3, service.write(context, mock(Pointer.class), 0, 3, false, false, "alice")
                .getBytesTransferred());

        verify(synchronization).synchronize(state, "alice");
    }

    @Test
    void shouldSynchronizeSequentialCopyAfterFinalWrite() throws NTStatusException, IOException {
        state.getStorageResource().setSize(6L);
        state.setSequentialWrite(true);
        FileSynchronizationService synchronization = mock(FileSynchronizationService.class);
        WriteService service = new WriteService(registry, mapper, mock(FileContentService.class),
                mock(TemporaryFileService.class), synchronization);
        when(mapper.toFileInfo(state)).thenReturn(mock(FileInfo.class));

        service.write(context, mock(Pointer.class), 0, 3, false, false, "alice");
        verify(synchronization, never()).synchronize(state, "alice");

        service.write(context, mock(Pointer.class), 3, 3, false, false, "alice");
        verify(synchronization).synchronize(state, "alice");
    }

    @Test
    void shouldRejectWriteWhenSynchronizationFails() throws IOException {
        FileSynchronizationService synchronization = mock(FileSynchronizationService.class);
        WriteService service = new WriteService(registry, mapper, mock(FileContentService.class),
                mock(TemporaryFileService.class), synchronization);
        doThrow(new IOException("Commit failed")).when(synchronization).synchronize(state, "alice");

        assertThrows(NTStatusException.class,
                () -> service.write(context, mock(Pointer.class), 0, 3, false, false, "alice"));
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
    void shouldMarkCreatedSequentialFileForDeferredSynchronization() throws NTStatusException {
        OpenService opens = mock(OpenService.class);
        UploadFileUseCase uploads = mock(UploadFileUseCase.class);
        FileInfo parent = mock(FileInfo.class);
        when(parent.getFileAttributes()).thenReturn(Set.of(FileAttributes.FILE_ATTRIBUTE_DIRECTORY));
        when(opens.findFileInfo("\\new", "alice")).thenReturn(Optional.empty());
        when(opens.findFileInfo("", "alice")).thenReturn(Optional.of(parent));
        StorageResource resource = new StorageResource();
        resource.setType(StorageResource.Type.FILE);
        resource.setSize(0L);
        when(uploads.createFile("\\new", "alice")).thenReturn(resource);

        new CreateService(mock(CreateDirectoryUseCase.class), uploads, opens, registry, mapper)
                .create("\\new", Set.of(CreateOptions.FILE_SEQUENTIAL_ONLY), 1L, "alice", Set.of(), null, 0);

        verify(registry).register(eq(1L), argThat(OpenFileState::isSequentialWrite));
    }

    @Test
    void shouldCloseReleasedTemporaryFile() throws IOException {
        TemporaryFileService temporaryFiles = mock(TemporaryFileService.class);
        FileSynchronizationService synchronization = mock(FileSynchronizationService.class);
        when(registry.release(1L)).thenReturn(state);

        new CloseService(registry, temporaryFiles, synchronization).close(context, "alice");

        verify(synchronization).synchronize(state, "alice");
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
        byte[] descriptor = new byte[20];
        descriptor[0] = 1;
        descriptor[3] = (byte) 0x80;
        when(security.getSecurityDescriptor("\\file.txt", "alice"))
                .thenReturn(Optional.of(descriptor));

        try (MockedStatic<SecurityDescriptorHandler> handler = mockStatic(SecurityDescriptorHandler.class)) {
            handler.when(() -> SecurityDescriptorHandler.securityDescriptorToString(descriptor)).thenReturn("D:");

            assertSame(descriptor,
                    new SecurityService(registry, mock(OpenService.class), security,
                            mock(UpdateSecurityDescriptorUseCase.class)).getSecurity(context, "alice"));
        }
    }

    @Test
    void shouldUseDefaultSecurityDescriptorWhenStoredDescriptorIsInvalid() throws NTStatusException {
        GetSecurityDescriptorUseCase security = mock(GetSecurityDescriptorUseCase.class);
        byte[] defaultDescriptor = {1, 2, 3};
        when(security.getSecurityDescriptor("\\file.txt", "alice"))
                .thenReturn(Optional.of(new byte[0]));

        try (MockedStatic<SecurityDescriptorHandler> handler = mockStatic(SecurityDescriptorHandler.class)) {
            handler.when(() -> SecurityDescriptorHandler.securityDescriptorToBytes(org.mockito.ArgumentMatchers.anyString()))
                    .thenReturn(defaultDescriptor);

            assertSame(defaultDescriptor,
                    new SecurityService(registry, mock(OpenService.class), security,
                            mock(UpdateSecurityDescriptorUseCase.class)).getSecurity(context, "alice"));
        }
    }

    @Test
    void shouldIgnoreInvalidSecurityDescriptorUpdate() throws NTStatusException {
        UpdateSecurityDescriptorUseCase updates = mock(UpdateSecurityDescriptorUseCase.class);
        byte[] invalidDescriptor = new byte[0];

        new SecurityService(registry, mock(OpenService.class), mock(GetSecurityDescriptorUseCase.class), updates)
                .setSecurity(context, invalidDescriptor, "alice");

        verify(updates, never()).updateSecurityDescriptor("\\file.txt", invalidDescriptor, "alice");
    }

    @Test
    void shouldReportMissingPathWhenQueryingSecurityByName() throws NTStatusException {
        OpenService opens = mock(OpenService.class);
        GetSecurityDescriptorUseCase security = mock(GetSecurityDescriptorUseCase.class);
        when(opens.findFileInfo("\\missing.txt", "alice")).thenReturn(Optional.empty());

        Optional<SecurityResult> result = new SecurityService(registry, opens, security,
                mock(UpdateSecurityDescriptorUseCase.class)).getSecurityByName("\\missing.txt", "alice");

        assertTrue(result.isEmpty());
        verify(security, never()).getSecurityDescriptor("\\missing.txt", "alice");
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
