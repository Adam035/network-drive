package io.github.adam035.desktopfs.infrastructure.winfsp.adapter;

import com.github.jnrwinfspteam.jnrwinfsp.api.MountOptions;
import io.github.adam035.desktopfs.infrastructure.winfsp.filesystem.WinFspFileSystemFactory;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class WinFspMountAdapterTest {

    @Test
    void shouldPropagateFileSystemCreationFailureBeforeMounting() {
        WinFspFileSystemFactory factory = mock(WinFspFileSystemFactory.class);
        RuntimeException failure = new IllegalStateException("unavailable");
        when(factory.createFileSystem("alice")).thenThrow(failure);
        WinFspMountAdapter adapter = new WinFspMountAdapter(mock(MountOptions.class), factory);

        assertSame(failure,
                assertThrows(RuntimeException.class, () -> adapter.mountVolume("alice", Path.of("Z:"))));
    }

}
