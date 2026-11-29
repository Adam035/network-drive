package io.github.adam035.networkdrive.application.port;

import io.github.adam035.networkdrive.application.dto.KeyPair;

public interface KeyGeneratorPort {

    KeyPair generateKeyPair();

}
