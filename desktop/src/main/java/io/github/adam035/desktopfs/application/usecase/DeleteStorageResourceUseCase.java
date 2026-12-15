package io.github.adam035.desktopfs.application.usecase;

import io.github.adam035.desktopfs.application.port.PathPort;
import io.github.adam035.desktopfs.application.port.StorageResourcePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DeleteStorageResourceUseCase {

    private final StorageResourcePort storageResourcePort;

    private final PathPort pathPort;

    public void deleteStorageResource(String path, String volumeLabel) {
        storageResourcePort.deleteStorageResource(pathPort.normalizePath(path, volumeLabel));
        log.info("Deleted storage resource {} on volume {}", path, volumeLabel);
    }

}
