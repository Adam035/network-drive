package io.github.adam035.desktopfs.application.port;

public interface AsymmetricEncryptionPort {

    byte[] encrypt(byte[] plaintext, byte[] publicKey);

    byte[] decrypt(byte[] ciphertext, byte[] privateKey);

}
