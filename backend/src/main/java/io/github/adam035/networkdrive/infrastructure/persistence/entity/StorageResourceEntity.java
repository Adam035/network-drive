package io.github.adam035.networkdrive.infrastructure.persistence.entity;

import io.github.adam035.networkdrive.domain.model.StorageResource;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "storage_resources", indexes = {
        @Index(name = "idx_storage_resources_path", columnList = "path", unique = true),
        @Index(name = "idx_storage_resources_parent_id", columnList = "parent_id")
})
@EqualsAndHashCode(callSuper = true)
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class StorageResourceEntity extends BaseEntity {

    private String name;

    private String path;

    private Long size;

    @Version
    @Column(columnDefinition = "bigint default 0", nullable = false)
    private Long revision;

    @JoinColumn(name = "parent_id")
    private String parentId;

    @ManyToOne
    @JoinColumn(name = "owner_id")
    private UserEntity owner;

    private StorageResource.Type type;

    private byte[] securityDescriptor;

}
