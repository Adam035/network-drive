package io.github.adam035.desktopfs.application.port;

import io.github.adam035.desktopfs.application.dto.VolumeKeyRewrapTask;

import java.util.Collection;

public interface DeviceEnrollmentPort {

    Collection<VolumeKeyRewrapTask> getPendingDeviceEnrollments(String deviceId);

    void completeDeviceEnrollment(String deviceId, String requestId, byte[] encryptedVolumeKey);

}
