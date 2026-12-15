package io.github.adam035.desktopfs.domain.service;

import io.github.adam035.desktopfs.application.service.FileEncryptionService;
import io.github.adam035.desktopfs.application.usecase.DownloadFileUseCase;
import io.github.adam035.desktopfs.domain.model.OpenFileState;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Arrays;

@Component
@RequiredArgsConstructor
public class FileContentService {

    private final DownloadFileUseCase downloadFileUseCase;

    private final TemporaryFileService temporaryFileService;

    public void ensureLoaded(OpenFileState state, long offset, long length, String volumeLabel) throws IOException {
        if (offset < 0 || length < 0) {
            throw new IllegalArgumentException("Invalid file range");
        }

        if (state.getTemporaryFile() == null) {
            temporaryFileService.setLength(state, state.getStorageResource().getSize());
        }

        if (length == 0) {
            return;
        }

        long first = offset / FileEncryptionService.CHUNK_SIZE;
        long last = (Math.addExact(offset, length) - 1) / FileEncryptionService.CHUNK_SIZE;

        for (long index = first; index <= last; index++) {
            if (state.getLoadedChunks().contains(index)) {
                continue;
            }

            long chunkStart = index * FileEncryptionService.CHUNK_SIZE;

            if (chunkStart < state.getPreservedSize()) {
                byte[] chunk = downloadFileUseCase.downloadChunk(
                        state.getStorageResource(), index, state.getCommittedSize(), volumeLabel
                );

                try {
                    int retainedLength = (int) Math.min(chunk.length, state.getPreservedSize() - chunkStart);
                    byte[] retained = Arrays.copyOf(chunk, retainedLength);

                    try {
                        temporaryFileService.write(state, chunkStart, retained);
                    } finally {
                        Arrays.fill(retained, (byte) 0);
                    }
                } finally {
                    Arrays.fill(chunk, (byte) 0);
                }
            }

            state.getLoadedChunks().add(index);
        }
    }

}
