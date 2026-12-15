package io.github.adam035.desktopfs.application.usecase;

import io.github.adam035.desktopfs.application.port.FilePort;
import io.github.adam035.desktopfs.application.port.PathPort;
import io.github.adam035.desktopfs.application.service.FileEncryptionService;
import io.github.adam035.desktopfs.domain.model.StorageResource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class UploadFileUseCase {

    private final FilePort filePort;

    private final PathPort pathPort;

    private final FileEncryptionService fileEncryptionService;

    public StorageResource createFile(String path, String volumeLabel) {
        return filePort.createFile(pathPort.normalizePath(path, volumeLabel));
    }

    public String uploadChunk(String fileId, long index, byte[] plaintext, String volumeLabel) {
        byte[] encryptedChunk = fileEncryptionService.encryptChunk(plaintext, fileId, index, volumeLabel);
        return filePort.uploadChunk(fileId, index, encryptedChunk);
    }

    public StorageResource commitChunks(
            String fileId,
            long size,
            Long expectedRevision,
            Map<Long, String> chunkKeys
    ) {
        return filePort.commitChunks(fileId, size, expectedRevision, chunkKeys);
    }

}
