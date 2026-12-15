package io.github.adam035.networkdrive.infrastructure.tink.adapter;

import com.google.crypto.tink.*;
import com.google.crypto.tink.hybrid.HpkeParameters;
import com.google.crypto.tink.hybrid.HybridConfig;
import io.github.adam035.networkdrive.application.dto.KeyPair;
import io.github.adam035.networkdrive.application.port.KeyGeneratorPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.security.GeneralSecurityException;

import static com.google.crypto.tink.hybrid.HpkeParameters.AeadId.AES_256_GCM;
import static com.google.crypto.tink.hybrid.HpkeParameters.KdfId.HKDF_SHA256;
import static com.google.crypto.tink.hybrid.HpkeParameters.KemId.DHKEM_X25519_HKDF_SHA256;
import static com.google.crypto.tink.hybrid.HpkeParameters.Variant.TINK;

@Component
@RequiredArgsConstructor
public class HpkeKeyGeneratorAdapter implements KeyGeneratorPort {

    private final Configuration tinkRegistry;

    @Override
    public KeyPair generateKeyPair() {
        try {
            HpkeParameters parameters = HpkeParameters.builder()
                    .setKemId(DHKEM_X25519_HKDF_SHA256)
                    .setKdfId(HKDF_SHA256)
                    .setAeadId(AES_256_GCM)
                    .setVariant(TINK)
                    .build();

            KeysetHandle privateHandle = KeysetHandle.generateNew(parameters, tinkRegistry);
            KeysetHandle publicHandle = privateHandle.getPublicKeysetHandle();

            byte[] privateKey = TinkProtoKeysetFormat.serializeKeyset(
                    privateHandle,
                    InsecureSecretKeyAccess.get(),
                    tinkRegistry
            );
            byte[] publicKey = TinkProtoKeysetFormat.serializeKeysetWithoutSecret(publicHandle, tinkRegistry);

            return new KeyPair(privateKey, publicKey);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Could not generate device key pair", e);
        }
    }

}
