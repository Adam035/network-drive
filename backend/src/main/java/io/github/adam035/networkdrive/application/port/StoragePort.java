package io.github.adam035.networkdrive.application.port;

import java.util.List;

public interface StoragePort {

    void uploadChunk(String storageKey, byte[] bytes);

    byte[] downloadChunk(String storageKey);

    long getChunkSize(String storageKey);

    void deleteFile(String storageKey);

    void deleteFiles(List<String> storageKeys);

    void deleteFileChunks(String storageKeyPrefix);

}
