package io.github.adam035.networkdrive.infrastructure.tink.adapter;

import io.github.adam035.networkdrive.application.port.SymmetricEncryptionPort;
import org.springframework.stereotype.Component;

import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.GeneralSecurityException;

@Component
public class AesGcmEncryptionAdapter implements SymmetricEncryptionPort {

    @Override
    public byte[] encrypt(byte[] plaintext, byte[] key, byte[] nonce) {
        validateKeyAndNonce(key, nonce);

        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    new SecretKeySpec(key, "AES"),
                    new GCMParameterSpec(128, nonce)
            );
            return cipher.doFinal(plaintext);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Encryption failed", e);
        }
    }

    @Override
    public byte[] decrypt(byte[] ciphertext, byte[] key, byte[] nonce) {
        validateKeyAndNonce(key, nonce);

        if (ciphertext == null || ciphertext.length < 16) {
            throw new IllegalArgumentException("Ciphertext is too short");
        }

        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(
                    Cipher.DECRYPT_MODE,
                    new SecretKeySpec(key, "AES"),
                    new GCMParameterSpec(128, nonce)
            );
            return cipher.doFinal(ciphertext);
        } catch (AEADBadTagException e) {
            throw new SecurityException("Ciphertext authentication failed", e);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Decryption failed", e);
        }
    }

    private static void validateKeyAndNonce(byte[] key, byte[] nonce) {
        if (key == null || key.length != 32) {
            throw new IllegalArgumentException("AES-256 key must have 32 bytes");
        }

        if (nonce == null || nonce.length != 12) {
            throw new IllegalArgumentException("GCM nonce must have 12 bytes");
        }
    }

}
