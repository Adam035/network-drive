package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.MoveStorageResourceCommand;
import io.github.adam035.networkdrive.application.exception.UnauthorizedException;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.application.port.StoragePort;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.File;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.DirectoryRepository;
import io.github.adam035.networkdrive.domain.repository.FileRepository;
import io.github.adam035.networkdrive.domain.repository.StorageResourceRepository;
import io.github.adam035.networkdrive.domain.service.AccessService;
import io.github.adam035.networkdrive.domain.service.DirectoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StorageResourceUseCasesTest {

    private AuthUserExtractorPort extractor;

    private AccessService access;

    private StorageResourceRepository resources;

    private DirectoryRepository directories;

    private User user;

    private Directory directory;

    @BeforeEach
    void setUp() {
        extractor = mock(AuthUserExtractorPort.class);
        access = mock(AccessService.class);
        resources = mock(StorageResourceRepository.class);
        directories = mock(DirectoryRepository.class);
        user = new User();
        user.setId("user-1");
        directory = new Directory();
        directory.setId("directory-1");
        directory.setPath("/alice/docs");
        when(extractor.extractUser()).thenReturn(Optional.of(user));
    }

    @Test
    void shouldCreateDirectoryUnderAccessibleParent() {
        DirectoryService service = mock(DirectoryService.class);
        Directory created = new Directory();
        when(service.findParentDirectoryByPath("/alice/docs/new"))
                .thenReturn(Optional.of(directory));
        when(access.canAccess(directory, user)).thenReturn(true);
        when(service.createDirectory("/alice/docs/new", directory, user)).thenReturn(created);
        when(directories.save(created)).thenReturn(created);

        assertSame(created, new CreateDirectoryUseCase(extractor, access, directories, service)
                .createDirectory("/alice/docs/new"));
    }

    @Test
    void shouldReturnChildrenOfAccessibleDirectory() {
        File child = new File();
        when(directories.findByPath("/alice/docs")).thenReturn(Optional.of(directory));
        when(access.canAccess(directory, user)).thenReturn(true);
        when(resources.findAllByParent(directory)).thenReturn(List.of(child));

        var result = new ReadDirectoryUseCase(directories, extractor, access, resources)
                .readDirectory("/alice/docs");

        assertSame(directory, result.directory());
        assertEquals(List.of(child), result.children());
    }

    @Test
    void shouldReturnAccessibleStorageResource() {
        when(resources.findByPath("/alice/docs")).thenReturn(Optional.of(directory));
        when(access.canAccess(directory, user)).thenReturn(true);

        assertSame(directory, new GetStorageResourceUseCase(extractor, access, resources)
                .getStorageResource("/alice/docs"));
    }

    @Test
    void shouldRejectSecurityDescriptorUpdateWithoutAccess() {
        when(resources.findByPath("/alice/docs")).thenReturn(Optional.of(directory));

        assertThrows(UnauthorizedException.class,
                () -> new UpdateSecurityDescriptorUseCase(extractor, access, resources)
                        .updateSecurityDescriptor("/alice/docs", new byte[]{1}));
    }

    @Test
    void shouldUpdateSecurityDescriptorWithAccess() {
        byte[] descriptor = {1, 2};
        when(resources.findByPath("/alice/docs")).thenReturn(Optional.of(directory));
        when(access.canAccess(directory, user)).thenReturn(true);

        new UpdateSecurityDescriptorUseCase(extractor, access, resources)
                .updateSecurityDescriptor("/alice/docs", descriptor);

        assertArrayEquals(descriptor, directory.getSecurityDescriptor());
        verify(resources).save(directory);
    }

    @Test
    void shouldRenameResourceWithinSameDirectory() {
        File file = new File();
        file.setPath("/alice/docs/old.txt");
        when(resources.findByPath("/alice/docs/old.txt")).thenReturn(Optional.of(file));
        when(access.canAccess(file, user)).thenReturn(true);

        new MoveStorageResourceUseCase(extractor, access, mock(DirectoryService.class),
                resources, directories, mock(DeleteStorageResourceUseCase.class))
                .moveStorageResource(new MoveStorageResourceCommand(
                        "/alice/docs/old.txt", "/alice/docs/new.txt", false));

        assertEquals("/alice/docs/new.txt", file.getPath());
        assertEquals("new.txt", file.getName());
        verify(resources).save(file);
    }

    @Test
    void shouldDeleteStoredChunksWhenDeletingFile() {
        FileRepository files = mock(FileRepository.class);
        StoragePort storage = mock(StoragePort.class);
        File file = new File();
        file.setId("file-1");
        file.setStorageKey("files/file-1");
        when(resources.findByPath("/alice/docs/file.txt")).thenReturn(Optional.of(file));
        when(files.findById("file-1")).thenReturn(Optional.of(file));
        when(access.canAccess(file, user)).thenReturn(true);

        new DeleteStorageResourceUseCase(resources, files, directories, storage, extractor, access)
                .deleteStorageResource("/alice/docs/file.txt");

        verify(storage).deleteFileChunks("files/file-1");
        verify(files).deleteAllById(List.of("file-1"));
    }

}
