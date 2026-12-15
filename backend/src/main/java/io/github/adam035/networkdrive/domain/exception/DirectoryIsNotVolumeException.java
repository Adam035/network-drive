package io.github.adam035.networkdrive.domain.exception;

public class DirectoryIsNotVolumeException extends RuntimeException {
    public DirectoryIsNotVolumeException(String directoryId) {
        super("Directory " + directoryId + " is not a volume");
    }
}
