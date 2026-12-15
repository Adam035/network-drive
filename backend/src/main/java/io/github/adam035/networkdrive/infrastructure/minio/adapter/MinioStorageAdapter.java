package io.github.adam035.networkdrive.infrastructure.minio.adapter;

import io.github.adam035.networkdrive.application.port.StoragePort;
import io.minio.*;
import io.minio.messages.DeleteError;
import io.minio.messages.DeleteObject;
import io.minio.messages.Item;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.ArrayList;

@Slf4j
@Service
@AllArgsConstructor
public class MinioStorageAdapter implements StoragePort {

    private final MinioClient minioClient;

    private final String bucket;

    @Override
    public void uploadChunk(String storageKey, byte[] bytes) {
        try {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucket)
                            .object(storageKey)
                            .stream(new ByteArrayInputStream(bytes), bytes.length, -1)
                            .build()
            );
            log.info("File chunk ({} B) uploaded to MinIO with storage key {}", bytes.length, storageKey);
        } catch (Exception e) {
            log.error("Cannot upload file chunk {} to MinIO", storageKey, e);
            throw new IllegalStateException("File chunk upload failed", e);
        }
    }

    @Override
    public byte[] downloadChunk(String storageKey) {
        try {
             try (InputStream fileContent = minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(bucket)
                            .object(storageKey)
                            .build()
            )) {
                return fileContent.readAllBytes();
            }
        } catch (Exception e) {
            log.error("Cannot download file chunk {} from MinIO", storageKey, e);
            throw new IllegalStateException("File chunk download failed", e);
        }
    }

    @Override
    public long getChunkSize(String storageKey) {
        try {
            return minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(bucket)
                            .object(storageKey)
                            .build()
            ).size();
        } catch (Exception e) {
            log.error("Cannot read size of file chunk {} from MinIO", storageKey, e);
            throw new IllegalStateException("File chunk is not available", e);
        }
    }

    @Override
    public void deleteFile(String storageKey) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucket)
                            .object(storageKey)
                            .build()
            );
            log.info("File with storage key {} deleted successfully from MinIO", storageKey);
        } catch (Exception e) {
            log.error("Cannot delete file {} from MinIO", storageKey, e);
        }
    }

    public void deleteFiles(List<String> storageKeys) {
        if (storageKeys.isEmpty()) {
            return;
        }

        List<DeleteObject> deleteObjects = storageKeys.stream()
                .map(DeleteObject::new)
                .toList();

        minioClient.removeObjects(
                RemoveObjectsArgs.builder()
                        .bucket(bucket)
                        .objects(deleteObjects)
                        .build()
        )
                .forEach(result -> {
                    try {
                        DeleteError deleteError = result.get();
                        log.error(deleteError.toString());
                    } catch (Exception e) {
                        log.error(e.getMessage());
                    }
                });

    }

    @Override
    public void deleteFileChunks(String storageKeyPrefix) {
        List<String> storageKeys = new ArrayList<>();

        try {
            for (Result<Item> result : minioClient.listObjects(
                    ListObjectsArgs.builder()
                            .bucket(bucket)
                            .prefix(storageKeyPrefix.concat("/"))
                            .recursive(true)
                            .build()
            )) {
                storageKeys.add(result.get().objectName());
            }
        } catch (Exception e) {
            log.error("Cannot list file chunks for prefix {} in MinIO", storageKeyPrefix, e);
            throw new IllegalStateException("Could not list file chunks", e);
        }

        deleteFiles(storageKeys);
    }

}
