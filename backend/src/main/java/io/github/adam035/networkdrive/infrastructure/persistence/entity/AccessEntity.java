package io.github.adam035.networkdrive.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Entity
@Table(name = "accesses", indexes = @Index(
        name = "idx_accesses_user_volume", columnList = "user_id, volume_id", unique = true
))
@EqualsAndHashCode(callSuper = true)
public class AccessEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "volume_id", nullable = false)
    private DirectoryEntity volume;

}
