package io.github.adam035.desktopfs.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.io.RandomAccessFile;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
public class OpenFileState {

    private String path;

    private StorageResource storageResource;

    private long allocationSize;

    private RandomAccessFile temporaryFile;

    private boolean isSynchronized = true;

    private long committedSize;

    private long preservedSize;

    private Long revision;

    private boolean sequentialWrite;

    private long nextExpectedWriteOffset;

    private final Set<Long> loadedChunks = new HashSet<>();

    private final Set<Long> dirtyChunks = new HashSet<>();

    public OpenFileState(String path, StorageResource storageResource) {
        this.path = path;
        this.storageResource = storageResource;
        this.allocationSize = storageResource.getSize();
        this.committedSize = storageResource.getSize();
        this.preservedSize = storageResource.getSize();
        this.revision = storageResource.getRevision();
    }

}
