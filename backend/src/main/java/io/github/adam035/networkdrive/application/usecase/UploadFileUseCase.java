package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.CommitFileChunksCommand;
import io.github.adam035.networkdrive.application.dto.FileUploadCommand;
import io.github.adam035.networkdrive.application.exception.StorageResourceAlreadyExistsException;
import io.github.adam035.networkdrive.application.exception.UnauthorizedException;
import io.github.adam035.networkdrive.application.mapper.FileUploadMapper;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.application.port.StoragePort;
import io.github.adam035.networkdrive.domain.exception.StorageResourceNotFoundException;
import io.github.adam035.networkdrive.domain.exception.UserDoesNotExist;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.File;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.DirectoryRepository;
import io.github.adam035.networkdrive.domain.repository.FileRepository;
import io.github.adam035.networkdrive.domain.service.AccessService;
import io.github.adam035.networkdrive.domain.service.DirectoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.time.Instant;

@Component
@RequiredArgsConstructor
@Slf4j
public class UploadFileUseCase {

    private static final int CHUNK_SIZE = 1024 * 1024;

    private static final int CHUNK_OVERHEAD = 28;

    private final FileRepository fileRepository;

    private final DirectoryRepository directoryRepository;

    private final DirectoryService directoryService;

    private final AuthUserExtractorPort authUserExtractorPort;

    private final AccessService accessService;

    private final FileUploadMapper fileUploadMapper;

    private final StoragePort storagePort;

    @Transactional
    public File uploadFile(FileUploadCommand command) {
        User user = authUserExtractorPort.extractUser()
                .orElseThrow(UserDoesNotExist::new);
        Directory parent = directoryService.findParentDirectoryByPath(command.path())
                .orElseThrow(() -> new StorageResourceNotFoundException(command.path()));

        if (!accessService.canAccess(parent, user)) {
            throw new UnauthorizedException();
        }

        if (fileRepository.findByPath(command.path()).isPresent()) {
            throw new StorageResourceAlreadyExistsException(command.path());
        }

        File file = fileUploadMapper.mapToModel(command, user);
        directoryService.addStorageResource(parent, file);
        File saved = fileRepository.save(file);
        log.info("Created file {} in directory {}", saved.getId(), parent.getId());
        return saved;
    }

    public String uploadChunk(String fileId, long index, byte[] encryptedChunk) {
        File file = getAccessibleFile(fileId);

        if (index < 0 || encryptedChunk == null
                || encryptedChunk.length < CHUNK_OVERHEAD
                || encryptedChunk.length > CHUNK_SIZE + CHUNK_OVERHEAD) {
            throw new IllegalArgumentException("Invalid encrypted file chunk");
        }

        String storageKey = file.getStorageKey().concat("/").concat(UUID.randomUUID().toString());
        storagePort.uploadChunk(storageKey, encryptedChunk);
        log.debug("Uploaded encrypted chunk {} for file {} with size {}", index, fileId, encryptedChunk.length);
        return storageKey;
    }

    @Transactional
    public File commitChunks(String fileId, CommitFileChunksCommand command) {
        File file = getAccessibleFile(fileId);

        if (!Objects.equals(file.getRevision(), command.expectedRevision())) {
            throw new OptimisticLockingFailureException("File has changed on another device");
        }

        if (command.size() < 0 || command.size() > Integer.MAX_VALUE || command.chunkKeys() == null) {
            throw new IllegalArgumentException("Invalid file chunk commit");
        }

        long chunkCount = (command.size() + CHUNK_SIZE - 1) / CHUNK_SIZE;
        Map<Long, String> previousKeys = file.getChunkKeys();
        Map<Long, String> nextKeys = new HashMap<>(previousKeys);

        for (Map.Entry<Long, String> entry : command.chunkKeys().entrySet()) {
            Long index = entry.getKey();
            String storageKey = entry.getValue();

            if (index == null || index < 0 || index >= chunkCount
                    || storageKey == null || !storageKey.startsWith(file.getStorageKey().concat("/"))) {
                throw new IllegalArgumentException("Invalid file chunk mapping");
            }

            long plaintextLength = Math.min(CHUNK_SIZE, command.size() - index * CHUNK_SIZE);

            long actualSize = storagePort.getChunkSize(storageKey);
            if (actualSize != plaintextLength + CHUNK_OVERHEAD) {
                log.warn("Invalid encrypted chunk size for file {} at index {}: expected {}, actual {}",
                        fileId, index, plaintextLength + CHUNK_OVERHEAD, actualSize);
                throw new IllegalArgumentException("Invalid encrypted file chunk size");
            }

            nextKeys.put(index, storageKey);
        }

        nextKeys.keySet().removeIf(index -> index >= chunkCount);

        if (command.size() > file.getSize() && file.getSize() % CHUNK_SIZE != 0
                && !command.chunkKeys().containsKey(file.getSize() / CHUNK_SIZE)) {
            throw new IllegalArgumentException("Expanded file chunk must be replaced");
        }

        if (command.size() < file.getSize() && command.size() % CHUNK_SIZE != 0
                && !command.chunkKeys().containsKey(command.size() / CHUNK_SIZE)) {
            throw new IllegalArgumentException("Truncated file chunk must be replaced");
        }

        for (long index = 0; index < chunkCount; index++) {
            if (!nextKeys.containsKey(index)) {
                throw new IllegalArgumentException("Missing encrypted file chunk");
            }
        }

        List<String> oldStorageKeys = new ArrayList<>(previousKeys.values());
        oldStorageKeys.removeAll(nextKeys.values());

        long sizeDifference = command.size() - file.getSize();
        file.setSize(command.size());
        file.setChunkKeys(nextKeys);
        file.setContentUpdatedAt(Instant.now());
        File saved = fileRepository.save(file);

        if (sizeDifference != 0) {
            Directory parent = directoryRepository.findById(file.getParentId())
                    .orElseThrow(() -> new StorageResourceNotFoundException(file.getParentId()));
            directoryService.updateSize(parent, sizeDifference);
        }

        if (!oldStorageKeys.isEmpty()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    try {
                        storagePort.deleteFiles(oldStorageKeys);
                    } catch (RuntimeException e) {
                        log.warn("Could not remove retired file chunks", e);
                    }
                }
            });
        }

        log.info("Committed file {} with size {}, revision {} and {} replaced chunks",
                fileId, command.size(), saved.getRevision(), command.chunkKeys().size());
        return saved;
    }

    private File getAccessibleFile(String fileId) {
        User user = authUserExtractorPort.extractUser()
                .orElseThrow(UserDoesNotExist::new);
        File file = fileRepository.findById(fileId)
                .orElseThrow(() -> new StorageResourceNotFoundException(fileId));

        if (!accessService.canAccess(file, user)) {
            throw new UnauthorizedException();
        }

        return file;
    }

}
