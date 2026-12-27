package io.github.adam035.desktopfs.infrastructure.security.adapter;

import com.google.crypto.tink.RegistryConfiguration;
import io.github.adam035.desktopfs.application.dto.KeyPair;
import io.github.adam035.desktopfs.infrastructure.tink.adapter.HpkeEncryptionAdapter;
import org.junit.jupiter.api.Test;

import java.security.GeneralSecurityException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SecurityAdaptersTest {

    @Test
    void shouldEncryptAndDecryptVolumeKeyWithGeneratedDeviceKeyPair() throws GeneralSecurityException {
        TinkKeyGeneratorAdapter generator = new TinkKeyGeneratorAdapter();
        KeyPair keys = generator.generateKeyPair();
        HpkeEncryptionAdapter encryption = new HpkeEncryptionAdapter(RegistryConfiguration.get());
        byte[] volumeKey = new byte[32];

        assertArrayEquals(volumeKey,
                encryption.decrypt(encryption.encrypt(volumeKey, keys.publicKey()), keys.privateKey()));
    }

    @Test
    void shouldRejectHpkeCiphertextForDifferentDevice() throws GeneralSecurityException {
        TinkKeyGeneratorAdapter generator = new TinkKeyGeneratorAdapter();
        KeyPair first = generator.generateKeyPair();
        KeyPair second = generator.generateKeyPair();
        HpkeEncryptionAdapter encryption = new HpkeEncryptionAdapter(RegistryConfiguration.get());
        byte[] ciphertext = encryption.encrypt(new byte[]{1}, first.publicKey());

        assertThrows(IllegalStateException.class, () -> encryption.decrypt(ciphertext, second.privateKey()));
    }

    @Test
    void shouldReturnEmptyWhenSecureStoreEntryDoesNotExist() {
        assertTrue(new DpapiSecureStoreAdapter().get(UUID.randomUUID().toString()).isEmpty());
    }

}
