package io.github.adam035.desktopfs.domain.service;

import io.github.adam035.desktopfs.application.service.FileEncryptionService;
import io.github.adam035.desktopfs.application.usecase.UploadFileUseCase;
import io.github.adam035.desktopfs.domain.model.OpenFileState;
import io.github.adam035.desktopfs.domain.model.StorageResource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;

@Component
@RequiredArgsConstructor
@Slf4j
public class FileSynchronizationService {

    private final TemporaryFileService temporaryFileService;

    private final UploadFileUseCase uploadFileUseCase;

    public void synchronize(OpenFileState state, String volumeLabel) throws IOException {
        synchronized (state) {
            if (state.isSynchronized()) {
                return;
            }

            long size = temporaryFileService.length(state);

            if (size != state.getStorageResource().getSize()) {
                throw new IOException("Local size does not match metadata");
            }

            long chunkCount = (size + FileEncryptionService.CHUNK_SIZE - 1) / FileEncryptionService.CHUNK_SIZE;
            Map<Long, String> replacements = new HashMap<>();
            log.debug("Synchronizing file {} at revision {} with size {} and {} dirty chunks",
                    state.getStorageResource().getId(), state.getRevision(), size, state.getDirtyChunks().size());

            for (long index : new TreeSet<>(state.getDirtyChunks())) {
                if (index >= chunkCount) {
                    continue;
                }

                long start = index * FileEncryptionService.CHUNK_SIZE;
                int length = (int) Math.min(FileEncryptionService.CHUNK_SIZE, size - start);
                byte[] plaintext = temporaryFileService.read(state, start, length);

                if (plaintext.length != length) {
                    throw new IOException("Incomplete local file chunk");
                }

                String storageKey;

                try {
                    storageKey = uploadFileUseCase.uploadChunk(
                            state.getStorageResource().getId(), index, plaintext, volumeLabel
                    );
                } finally {
                    Arrays.fill(plaintext, (byte) 0);
                }

                if (storageKey == null || storageKey.isBlank()) {
                    throw new IOException("File chunk upload returned no storage key");
                }

                replacements.put(index, storageKey);
                log.debug("Uploaded chunk {} for file {}", index, state.getStorageResource().getId());
            }

            StorageResource committed = uploadFileUseCase.commitChunks(
                    state.getStorageResource().getId(), size, state.getRevision(), replacements
            );

            if (committed == null || committed.getRevision() == null) {
                throw new IOException("File chunk commit returned no revision");
            }

            state.setRevision(committed.getRevision());
            state.setCommittedSize(size);
            state.setPreservedSize(size);
            state.getStorageResource().setRevision(committed.getRevision());
            state.getDirtyChunks().clear();
            state.setSynchronized(true);
            log.info("Synchronized file {} at revision {} with size {} and {} replaced chunks",
                    state.getStorageResource().getId(), committed.getRevision(), size, replacements.size());
        }
    }

}
