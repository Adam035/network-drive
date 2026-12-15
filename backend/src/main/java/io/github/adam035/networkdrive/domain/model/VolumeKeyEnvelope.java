package io.github.adam035.networkdrive.domain.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VolumeKeyEnvelope {

    private String id;

    private Directory volume;

    private byte[] encryptedKey;

    private Device device;

    private RecoveryKey recoveryKey;

    private Status status;

    public enum Status {
        ACTIVE,
        RETIRED
    }

}
