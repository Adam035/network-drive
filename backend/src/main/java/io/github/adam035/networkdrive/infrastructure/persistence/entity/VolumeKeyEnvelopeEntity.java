package io.github.adam035.networkdrive.infrastructure.persistence.entity;

import io.github.adam035.networkdrive.domain.model.VolumeKeyEnvelope;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Entity
@Table(name = "volume_key_envelopes", indexes = @Index(
        name = "idx_volume_key_envelopes_volume_device_status", columnList = "volume_id, device_id, status"
))
@EqualsAndHashCode(callSuper = true)
public class VolumeKeyEnvelopeEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "volume_id", nullable = false)
    private DirectoryEntity volume;

    @Column(name = "encrypted_key", nullable = false)
    private byte[] encryptedKey;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id")
    private DeviceEntity device;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recovery_key_id")
    private RecoveryKeyEntity recoveryKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VolumeKeyEnvelope.Status status;

}
