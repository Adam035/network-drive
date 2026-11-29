package io.github.adam035.networkdrive.application.dto;

public record KeyPair(
        byte[] privateKey,
        byte[] publicKey
) {
}
