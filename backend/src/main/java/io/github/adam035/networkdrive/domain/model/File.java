package io.github.adam035.networkdrive.domain.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;
import java.time.Instant;

import static io.github.adam035.networkdrive.domain.model.StorageResource.Type.FILE;

@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
public class File extends StorageResource {

    private String storageKey;

    private String checksum;

    private Map<Long, String> chunkKeys = new HashMap<>();

    private Instant contentUpdatedAt;

    public File() {
        setType(FILE);
    }

}
