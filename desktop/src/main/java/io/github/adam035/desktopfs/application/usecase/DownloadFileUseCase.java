package io.github.adam035.desktopfs.application.usecase;

import io.github.adam035.desktopfs.application.port.FilePort;
import io.github.adam035.desktopfs.application.service.FileEncryptionService;
import io.github.adam035.desktopfs.domain.model.StorageResource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
@RequiredArgsConstructor
public class DownloadFileUseCase {

    private final FilePort filePort;

    private final FileEncryptionService fileEncryptionService;

    public byte[] downloadFile(StorageResource file, long offset, int length, String volumeLabel) {
        if (offset < 0 || length < 0) {
            throw new IllegalArgumentException("Invalid file range");
        }

        if (length == 0 || offset >= file.getSize()) {
            return new byte[0];
        }

        int count = (int) Math.min((long) length, file.getSize() - offset);
        byte[] result = new byte[count];
        long first = offset / FileEncryptionService.CHUNK_SIZE;
        long last = (offset + count - 1) / FileEncryptionService.CHUNK_SIZE;

        for (long index = first; index <= last; index++) {
            byte[] chunk = downloadChunk(file, index, volumeLabel);

            try {
                long chunkStart = index * FileEncryptionService.CHUNK_SIZE;
                long copyStart = Math.max(offset, chunkStart);
                long copyEnd = Math.min(offset + count, chunkStart + chunk.length);
                System.arraycopy(
                        chunk,
                        Math.toIntExact(copyStart - chunkStart),
                        result,
                        Math.toIntExact(copyStart - offset),
                        Math.toIntExact(copyEnd - copyStart)
                );
            } finally {
                Arrays.fill(chunk, (byte) 0);
            }
        }

        return result;
    }

    public byte[] downloadChunk(StorageResource file, long index, String volumeLabel) {
        return downloadChunk(file, index, file.getSize(), volumeLabel);
    }

    public byte[] downloadChunk(StorageResource file, long index, long committedSize, String volumeLabel) {
        long start = index * FileEncryptionService.CHUNK_SIZE;

        if (index < 0 || start >= committedSize) {
            throw new IllegalArgumentException("Invalid file chunk index");
        }

        int expectedLength = (int) Math.min(FileEncryptionService.CHUNK_SIZE, committedSize - start);
        byte[] encryptedChunk = filePort.downloadChunk(file.getId(), index, file.getRevision());
        return fileEncryptionService.decryptChunk(encryptedChunk, file.getId(), index, expectedLength, volumeLabel);
    }

}
