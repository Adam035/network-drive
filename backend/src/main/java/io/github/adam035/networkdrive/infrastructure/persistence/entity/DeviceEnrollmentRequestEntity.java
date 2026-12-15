package io.github.adam035.networkdrive.infrastructure.persistence.entity;

import io.github.adam035.networkdrive.domain.model.DeviceEnrollmentRequest;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "device_enrollment_requests", indexes = @Index(
        name = "idx_device_enrollment_requests_status_volume", columnList = "status, volume_id"
))
public class DeviceEnrollmentRequestEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "device_id", nullable = false)
    private DeviceEntity device;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "volume_id", nullable = false)
    private DirectoryEntity volume;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DeviceEnrollmentRequest.Status status;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

}
