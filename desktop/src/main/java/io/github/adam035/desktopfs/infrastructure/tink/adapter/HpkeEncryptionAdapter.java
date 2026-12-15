package io.github.adam035.desktopfs.infrastructure.tink.adapter;

import com.google.crypto.tink.Configuration;
import com.google.crypto.tink.HybridDecrypt;
import com.google.crypto.tink.HybridEncrypt;
import com.google.crypto.tink.InsecureSecretKeyAccess;
import com.google.crypto.tink.KeysetHandle;
import com.google.crypto.tink.TinkProtoKeysetFormat;
import io.github.adam035.desktopfs.application.port.AsymmetricEncryptionPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;

@Component
@RequiredArgsConstructor
public class HpkeEncryptionAdapter implements AsymmetricEncryptionPort {

    private static final byte[] CONTEXT_INFO = "network-drive/vk-envelope/v1".getBytes(StandardCharsets.UTF_8);

    private final Configuration tinkRegistry;

    @Override
    public byte[] encrypt(byte[] plaintext, byte[] publicKey) {
        try {
            KeysetHandle keysetHandle = TinkProtoKeysetFormat.parseKeysetWithoutSecret(
                    publicKey,
                    tinkRegistry
            );
            HybridEncrypt encryptor = keysetHandle.getPrimitive(tinkRegistry, HybridEncrypt.class);

            return encryptor.encrypt(plaintext, CONTEXT_INFO);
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

            return decryptor.decrypt(ciphertext, CONTEXT_INFO);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HPKE decryption failed", e);
        }
    }

}
