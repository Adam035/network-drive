package io.github.adam035.desktopfs.application.usecase;

import io.github.adam035.desktopfs.application.port.PathPort;
import io.github.adam035.desktopfs.application.port.StorageResourcePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class MoveStorageResourceUseCase {

    private final StorageResourcePort storageResourcePort;

    private final PathPort pathPort;

    public void moveStorageResource(String oldPath, String newPath, boolean replaceIfExists, String volumeLabel) {
        storageResourcePort.moveStorageResource(
                pathPort.normalizePath(oldPath, volumeLabel),
                pathPort.normalizePath(newPath, volumeLabel),
                replaceIfExists
        );
        log.info("Moved storage resource from {} to {} on volume {}", oldPath, newPath, volumeLabel);
    }

}
