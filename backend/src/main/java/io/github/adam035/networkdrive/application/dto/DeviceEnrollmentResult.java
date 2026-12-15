package io.github.adam035.networkdrive.application.dto;

public record DeviceEnrollmentResult(
        String deviceId,
        String recoveryCode,
        Status status
) {

    public enum Status {
        PENDING,
        COMPLETED
    }

}
