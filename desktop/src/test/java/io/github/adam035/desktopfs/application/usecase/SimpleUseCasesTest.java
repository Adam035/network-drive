package io.github.adam035.desktopfs.application.usecase;

import io.github.adam035.desktopfs.application.dto.ReadDirectoryResult;
import io.github.adam035.desktopfs.application.dto.VolumeResult;
import io.github.adam035.desktopfs.application.port.DirectoryPort;
import io.github.adam035.desktopfs.application.port.PathPort;
import io.github.adam035.desktopfs.application.port.SecurityPort;
import io.github.adam035.desktopfs.application.port.StorageResourcePort;
import io.github.adam035.desktopfs.application.port.VolumePort;
import io.github.adam035.desktopfs.domain.model.Directory;
import io.github.adam035.desktopfs.domain.model.StorageResource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SimpleUseCasesTest {

    private PathPort paths;

    private DirectoryPort directories;

    private StorageResourcePort resources;

    @BeforeEach
    void setUp() {
        paths = mock(PathPort.class);
        directories = mock(DirectoryPort.class);
        resources = mock(StorageResourcePort.class);
        when(paths.normalizePath("/docs", "alice")).thenReturn("/alice/docs");
    }

    @Test
    void shouldCreateDirectoryAtNormalizedPath() {
        Directory expected = new Directory();
        when(directories.createDirectory("/alice/docs")).thenReturn(expected);

        assertSame(expected, new CreateDirectoryUseCase(directories, paths).createDirectory("/docs", "alice"));
    }

    @Test
    void shouldReadDirectoryAtNormalizedPath() {
        ReadDirectoryResult expected = mock(ReadDirectoryResult.class);
        when(directories.readDirectory("/alice/docs")).thenReturn(expected);

        assertSame(expected, new ReadDirectoryUseCase(directories, paths).readDirectory("/docs", "alice"));
    }

    @Test
    void shouldDeleteResourceAtNormalizedPath() {
        new DeleteStorageResourceUseCase(resources, paths).deleteStorageResource("/docs", "alice");

        verify(resources).deleteStorageResource("/alice/docs");
    }

    @Test
    void shouldFindResourceAtNormalizedPath() {
        StorageResource expected = new StorageResource();
        when(resources.getStorageResource("/alice/docs")).thenReturn(Optional.of(expected));

        assertEquals(Optional.of(expected),
                new GetStorageResourceUseCase(resources, paths).getStorageResource("/docs", "alice"));
    }

    @Test
    void shouldReturnSecurityDescriptorOfNormalizedResource() {
        StorageResource resource = new StorageResource();
        resource.setSecurityDescriptor(new byte[]{1, 2});
        when(resources.getStorageResource("/alice/docs")).thenReturn(Optional.of(resource));

        assertArrayEquals(new byte[]{1, 2},
                new GetSecurityDescriptorUseCase(resources, paths)
                        .getSecurityDescriptor("/docs", "alice").orElseThrow());
    }

    @Test
    void shouldUpdateSecurityDescriptorAtNormalizedPath() {
        SecurityPort security = mock(SecurityPort.class);
        byte[] descriptor = {1, 2};

        new UpdateSecurityDescriptorUseCase(security, paths)
                .updateSecurityDescriptor("/docs", descriptor, "alice");

        verify(security).updateSecurityDescriptor("/alice/docs", descriptor);
    }

    @Test
    void shouldMoveResourceBetweenNormalizedPaths() {
        when(paths.normalizePath("/new", "alice")).thenReturn("/alice/new");

        new MoveStorageResourceUseCase(resources, paths)
                .moveStorageResource("/docs", "/new", true, "alice");

        verify(resources).moveStorageResource("/alice/docs", "/alice/new", true);
    }

    @Test
    void shouldReturnVolumeByLabel() {
        VolumePort volumes = mock(VolumePort.class);
        VolumeResult expected = mock(VolumeResult.class);
        when(volumes.getVolume("alice")).thenReturn(Optional.of(expected));

        assertEquals(Optional.of(expected), new GetVolumeUseCase(volumes).getVolume("alice"));
    }

}
