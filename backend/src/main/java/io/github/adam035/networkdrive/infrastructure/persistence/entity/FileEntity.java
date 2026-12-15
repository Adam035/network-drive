package io.github.adam035.networkdrive.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "files")
@EqualsAndHashCode(callSuper = true)
@PrimaryKeyJoinColumn(name = "id")
public class FileEntity extends StorageResourceEntity {

    @Column(name = "storage_key", nullable = false, unique = true, updatable = false)
    private String storageKey;

    // TODO: @Column(nullable = false)
    private String checksum;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "file_chunks", joinColumns = @JoinColumn(name = "file_id"))
    @MapKeyColumn(name = "chunk_index")
    @Column(name = "storage_key", nullable = false)
    private Map<Long, String> chunkKeys = new HashMap<>();

    @Column(name = "content_updated_at")
    private Instant contentUpdatedAt;

}
