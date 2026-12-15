package io.github.adam035.desktopfs.infrastructure.winfsp.adapter;

import com.github.jnrwinfspteam.jnrwinfsp.api.MountOptions;
import com.github.jnrwinfspteam.jnrwinfsp.service.ServiceException;
import com.github.jnrwinfspteam.jnrwinfsp.service.ServiceRunner;
import io.github.adam035.desktopfs.application.port.MountPort;
import io.github.adam035.desktopfs.infrastructure.winfsp.filesystem.WinFspFileSystem;
import io.github.adam035.desktopfs.infrastructure.winfsp.filesystem.WinFspFileSystemFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.file.Path;

@Component
@RequiredArgsConstructor
@Slf4j
public class WinFspMountAdapter implements MountPort {

    private static final String SERVICE_NAME = "NetworkDrive";

    private final MountOptions winFspMountOptions;

    private final WinFspFileSystemFactory winFspFileSystemFactory;

    @Override
    public void mountVolume(String volumeLabel, Path path) {
        log.info("Mounting volume {} at {}", volumeLabel, path);
        try {
            WinFspFileSystem winFspFileSystem = winFspFileSystemFactory.createFileSystem(volumeLabel);
            ServiceRunner.mountLocalDriveAsService(SERVICE_NAME, winFspFileSystem, path, winFspMountOptions);
            log.info("Mounted volume {} at {}", volumeLabel, path);
        } catch (ServiceException e) {
            log.error("Cannot mount volume {} at {}", volumeLabel, path, e);
            throw new RuntimeException(e); // TODO
        } catch (RuntimeException e) {
            log.error("Cannot mount volume {} at {}", volumeLabel, path, e);
            throw e;
        }
    }

}
