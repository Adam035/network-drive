package io.github.adam035.desktopfs.infrastructure.winfsp.service;

import com.github.jnrwinfspteam.jnrwinfsp.api.OpenContext;
import io.github.adam035.desktopfs.domain.model.OpenFileState;
import io.github.adam035.desktopfs.domain.registry.OpenFileStateRegistry;
import io.github.adam035.desktopfs.domain.service.FileSynchronizationService;
import io.github.adam035.desktopfs.domain.service.TemporaryFileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class CloseService {

    private final OpenFileStateRegistry openFileStateRegistry;

    private final TemporaryFileService temporaryFileService;

    private final FileSynchronizationService synchronizationService;

    public void close(OpenContext ctx, String volumeLabel) {
        OpenFileState openFileState = openFileStateRegistry.release(ctx.getFileHandle());

        if (openFileState == null) {
            return;
        }

        try {
            synchronizationService.synchronize(openFileState, volumeLabel);
        } catch (IOException | RuntimeException e) {
            log.error("Cannot synchronize file {} on close", openFileState.getPath(), e);
        }

        try {
            var retainedPath = temporaryFileService.close(openFileState);

            if (retainedPath != null) {
                log.error("Unsynchronized file {} retained at {}", openFileState.getPath(), retainedPath);
            }
        } catch (IOException e) {
            log.error("Cannot close staging file {}", openFileState.getPath(), e);
        }
    }
}
