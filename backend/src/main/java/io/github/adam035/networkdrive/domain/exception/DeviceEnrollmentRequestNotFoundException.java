package io.github.adam035.networkdrive.domain.exception;

public class DeviceEnrollmentRequestNotFoundException extends RuntimeException {
    public DeviceEnrollmentRequestNotFoundException(String requestId) {
        super("Device enrollment request " + requestId + " was not found");
    }
}
