package io.github.adam035.desktopfs.application.port;

public interface EncryptionPort {

    byte[] encrypt(byte[] plaintext, byte[] key, byte[] nonce, byte[] associatedData);

    byte[] decrypt(byte[] ciphertext, byte[] key, byte[] nonce, byte[] associatedData);

}
