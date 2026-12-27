package io.github.adam035.networkdrive.infrastructure.tink.adapter;

import com.google.crypto.tink.RegistryConfiguration;
import com.google.crypto.tink.hybrid.HybridConfig;
import io.github.adam035.networkdrive.application.dto.KeyPair;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.security.GeneralSecurityException;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EncryptionAdaptersTest {

    @BeforeAll
    static void setUpTink() throws GeneralSecurityException {
        HybridConfig.register();
    }

    @Test
    void shouldDecryptAesGcmCiphertextWithMatchingKeyAndNonce() {
        AesGcmEncryptionAdapter adapter = new AesGcmEncryptionAdapter();
        byte[] key = new byte[32];
        byte[] nonce = new byte[12];
        byte[] plaintext = "volume key".getBytes();

        assertArrayEquals(plaintext, adapter.decrypt(adapter.encrypt(plaintext, key, nonce), key, nonce));
    }

    @ParameterizedTest
    @CsvSource({"31, 12", "32, 11", "33, 12", "32, 13"})
    void shouldRejectInvalidAesKeyOrNonceLength(int keyLength, int nonceLength) {
        AesGcmEncryptionAdapter adapter = new AesGcmEncryptionAdapter();

        assertThrows(IllegalArgumentException.class,
                () -> adapter.encrypt(new byte[1], new byte[keyLength], new byte[nonceLength]));
    }

    @Test
    void shouldRejectTamperedAesGcmCiphertext() {
        AesGcmEncryptionAdapter adapter = new AesGcmEncryptionAdapter();
        byte[] key = new byte[32];
        byte[] nonce = new byte[12];
        byte[] ciphertext = adapter.encrypt(new byte[]{1, 2, 3}, key, nonce);
        ciphertext[ciphertext.length - 1] ^= 1;

        assertThrows(SecurityException.class, () -> adapter.decrypt(ciphertext, key, nonce));
    }

    @Test
    void shouldDecryptHpkeCiphertextWithGeneratedPrivateKey() throws GeneralSecurityException {
        var registry = RegistryConfiguration.get();
        KeyPair keys = new HpkeKeyGeneratorAdapter(registry).generateKeyPair();
        HpkeEncryptionAdapter adapter = new HpkeEncryptionAdapter(registry);
        byte[] plaintext = "volume key".getBytes();

        assertArrayEquals(plaintext, adapter.decrypt(adapter.encrypt(plaintext, keys.publicKey()), keys.privateKey()));
    }

    @Test
    void shouldRejectHpkeCiphertextWithAnotherPrivateKey() throws GeneralSecurityException {
        var registry = RegistryConfiguration.get();
        HpkeKeyGeneratorAdapter generator = new HpkeKeyGeneratorAdapter(registry);
        KeyPair first = generator.generateKeyPair();
        KeyPair second = generator.generateKeyPair();
        HpkeEncryptionAdapter adapter = new HpkeEncryptionAdapter(registry);
        byte[] ciphertext = adapter.encrypt(new byte[]{1}, first.publicKey());

        assertThrows(IllegalStateException.class, () -> adapter.decrypt(ciphertext, second.privateKey()));
    }

}
