package io.github.adam035.networkdrive.infrastructure.tink.adapter;

import com.google.crypto.tink.*;
import io.github.adam035.networkdrive.application.port.AsymmetricEncryptionPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.security.GeneralSecurityException;

@Component
@RequiredArgsConstructor
public class HpkeEncryptionAdapter implements AsymmetricEncryptionPort {

    private final byte[] tinkSecret;

    private final Configuration tinkRegistry;

    @Override
    public byte[] encrypt(byte[] plaintext, byte[] publicKey) {
        try {
            KeysetHandle keysetHandle = TinkProtoKeysetFormat.parseKeysetWithoutSecret(
                    publicKey,
                    tinkRegistry
            );
            HybridEncrypt encryptor = keysetHandle.getPrimitive(tinkRegistry, HybridEncrypt.class);

            return encryptor.encrypt(plaintext, tinkSecret);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HPKE encryption failed", e);
        }
    }

    @Override
    public byte[] decrypt(byte[] ciphertext, byte[] privateKey) {
        try {
            KeysetHandle keysetHandle = TinkProtoKeysetFormat.parseKeyset(
                    privateKey,
                    InsecureSecretKeyAccess.get(),
                    tinkRegistry
            );
            HybridDecrypt decryptor = keysetHandle.getPrimitive(tinkRegistry, HybridDecrypt.class);

            return decryptor.decrypt(ciphertext, tinkSecret);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HPKE decryption failed", e);
        }
    }

}
