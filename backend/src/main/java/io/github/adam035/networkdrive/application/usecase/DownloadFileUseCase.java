package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.exception.UnauthorizedException;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.application.port.StoragePort;
import io.github.adam035.networkdrive.domain.exception.StorageResourceNotFoundException;
import io.github.adam035.networkdrive.domain.exception.UserDoesNotExist;
import io.github.adam035.networkdrive.domain.model.File;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.FileRepository;
import io.github.adam035.networkdrive.domain.service.AccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.dao.OptimisticLockingFailureException;

import java.util.Objects;

@Component
@RequiredArgsConstructor
@Slf4j
public class DownloadFileUseCase {

    private static final int CHUNK_SIZE = 1024 * 1024;

    private final AuthUserExtractorPort authUserExtractorPort;

    private final AccessService accessService;

    private final FileRepository fileRepository;

    private final StoragePort storagePort;

    public byte[] downloadFileChunk(String fileId, long index, Long expectedRevision) {
        User user = authUserExtractorPort.extractUser()
                .orElseThrow(UserDoesNotExist::new);
        File file = fileRepository.findById(fileId)
                .orElseThrow(() -> new StorageResourceNotFoundException(fileId));

        if (!accessService.canAccess(file, user)) {
            throw new UnauthorizedException();
        }

        if (!Objects.equals(file.getRevision(), expectedRevision)) {
            throw new OptimisticLockingFailureException("File has changed on another device");
        }

        if (index < 0 || index >= (file.getSize() + CHUNK_SIZE - 1) / CHUNK_SIZE) {
            throw new IllegalArgumentException("Invalid file chunk index");
        }

        String storageKey = file.getChunkKeys().get(index);

        if (storageKey == null) {
            throw new IllegalStateException("Encrypted file chunk is not available");
        }

        byte[] bytes = storagePort.downloadChunk(storageKey);
        long plaintextLength = Math.min(CHUNK_SIZE, file.getSize() - index * CHUNK_SIZE);

        if (bytes == null || bytes.length != plaintextLength + 28) {
            log.warn("Incomplete encrypted chunk {} for file {}", index, fileId);
            throw new IllegalStateException("Incomplete encrypted file chunk");
        }

        log.debug("Downloaded encrypted chunk {} for file {} with size {}", index, fileId, bytes.length);
        return bytes;
    }

}
