package io.github.adam035.desktopfs.application.port;

public interface VolumeKeyPort {

    byte[] getEncryptedVolumeKey(String volumeLabel, String deviceId);

}
