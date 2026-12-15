package io.github.adam035.desktopfs.application.port;

import io.github.adam035.desktopfs.domain.model.StorageResource;

import java.util.Map;

public interface FilePort {

    StorageResource createFile(String path);

    byte[] downloadChunk(String fileId, long index, Long expectedRevision);

    String uploadChunk(String fileId, long index, byte[] encryptedChunk);

    StorageResource commitChunks(String fileId, long size, Long expectedRevision, Map<Long, String> chunkKeys);

}
