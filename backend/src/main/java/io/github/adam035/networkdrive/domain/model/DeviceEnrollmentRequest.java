package io.github.adam035.networkdrive.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class DeviceEnrollmentRequest {

    private String id;

    private Device device;

    private Directory volume;

    private Status status;

    private Instant createdAt;

    private Instant updatedAt;

    private Instant expiresAt;

    public enum Status {
        PENDING,
        COMPLETED,
        CANCELED,
        EXPIRED
    }

}
