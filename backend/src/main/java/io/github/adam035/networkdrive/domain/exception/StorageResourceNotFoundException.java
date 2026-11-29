package io.github.adam035.networkdrive.domain.exception;

public class StorageResourceNotFoundException extends RuntimeException {
    public StorageResourceNotFoundException(String path) {
        super(String.format("Storage resource %s was not found", path));
    }
}
