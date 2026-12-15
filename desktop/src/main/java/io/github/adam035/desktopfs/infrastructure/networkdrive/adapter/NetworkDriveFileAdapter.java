package io.github.adam035.desktopfs.infrastructure.networkdrive.adapter;

import io.github.adam035.desktopfs.application.auth.AuthSession;
import io.github.adam035.desktopfs.application.port.FilePort;
import io.github.adam035.desktopfs.domain.model.StorageResource;
import io.github.adam035.desktopfs.infrastructure.networkdrive.dto.CommitFileChunksRequest;
import io.github.adam035.desktopfs.infrastructure.networkdrive.dto.FileUploadRequest;
import io.github.adam035.desktopfs.infrastructure.networkdrive.dto.UploadChunkResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class NetworkDriveFileAdapter implements FilePort {

    private final AuthSession authSession;

    private final RestClient networkDriveClient;

    @Override
    @CacheEvict(cacheNames = {"storageResources", "directoryListings"}, allEntries = true)
    public StorageResource createFile(String path) {
        return networkDriveClient.post()
                .uri("/files")
                .header("Authorization", "Bearer ".concat(accessToken()))
                .body(new FileUploadRequest(path))
                .retrieve()
                .body(StorageResource.class);
    }

    @Override
    @Cacheable(cacheNames = "fileChunks", key = "{#fileId, #index, #expectedRevision, @authSession.getAccessToken().orElseThrow()}", unless = "#result == null")
    public byte[] downloadChunk(String fileId, long index, Long expectedRevision) {
        return networkDriveClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/files/".concat(fileId).concat("/chunks/").concat(String.valueOf(index)))
                        .queryParam("revision", expectedRevision)
                        .build())
                .header("Authorization", "Bearer ".concat(accessToken()))
                .retrieve()
                .body(byte[].class);
    }

    @Override
    public String uploadChunk(String fileId, long index, byte[] encryptedChunk) {
        UploadChunkResponse response = networkDriveClient.post()
                .uri("/files/".concat(fileId).concat("/chunks/").concat(String.valueOf(index)))
                .header("Authorization", "Bearer ".concat(accessToken()))
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(encryptedChunk)
                .retrieve()
                .body(UploadChunkResponse.class);

        return response == null ? null : response.storageKey();
    }

    @Override
    @CacheEvict(cacheNames = {"storageResources", "directoryListings", "fileChunks"}, allEntries = true)
    public StorageResource commitChunks(String fileId, long size, Long expectedRevision, Map<Long, String> chunkKeys) {
        return networkDriveClient.post()
                .uri("/files/".concat(fileId).concat("/chunks/commit"))
                .header("Authorization", "Bearer ".concat(accessToken()))
                .body(new CommitFileChunksRequest(size, expectedRevision, chunkKeys))
                .retrieve()
                .body(StorageResource.class);
    }

    private String accessToken() {
        return authSession.getAccessToken()
                .orElseThrow(() -> new IllegalStateException("Access token is not available"));
    }

}
