package io.github.adam035.networkdrive.application.port;

public interface SymmetricEncryptionPort {

    byte[] encrypt(byte[] plaintext, byte[] key, byte[] nonce);

    byte[] decrypt(byte[] ciphertext, byte[] key, byte[] nonce);

}
