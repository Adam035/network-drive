package io.github.adam035.networkdrive.domain.service;

import io.github.adam035.networkdrive.domain.exception.AccountTierDoesNotExistException;
import io.github.adam035.networkdrive.domain.model.AccountTier;
import io.github.adam035.networkdrive.domain.model.Device;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.RecoveryKey;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.model.VolumeKeyEnvelope;
import io.github.adam035.networkdrive.domain.repository.AccountTierRepository;
import io.github.adam035.networkdrive.domain.repository.RecoveryKeyRepository;
import io.github.adam035.networkdrive.domain.repository.VolumeKeyEnvelopeRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static io.github.adam035.networkdrive.domain.model.VolumeKeyEnvelope.Status.ACTIVE;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class KeyServicesTest {

    @Test
    void shouldReturnFreeAccountTierWhenConfigured() {
        AccountTierRepository repository = mock(AccountTierRepository.class);
        AccountTier tier = new AccountTier();
        when(repository.findByName("Free")).thenReturn(Optional.of(tier));

        assertSame(tier, new AccountTierService(repository).getFreeAccountTier());
    }

    @Test
    void shouldRejectMissingFreeAccountTier() {
        AccountTierRepository repository = mock(AccountTierRepository.class);

        assertThrows(AccountTierDoesNotExistException.class,
                () -> new AccountTierService(repository).getFreeAccountTier());
    }

    @Test
    void shouldPersistRecoveryKeyForUser() {
        RecoveryKeyRepository repository = mock(RecoveryKeyRepository.class);
        User user = new User();
        byte[] publicKey = {1};
        byte[] privateKey = {2};
        byte[] nonce = {3};

        new RecoveryKeyService(repository).createRecoveryKey(user, publicKey, privateKey, nonce);

        ArgumentCaptor<RecoveryKey> captor = ArgumentCaptor.forClass(RecoveryKey.class);
        verify(repository).save(captor.capture());
        assertSame(user, captor.getValue().getUser());
        assertArrayEquals(publicKey, captor.getValue().getPublicKey());
        assertArrayEquals(privateKey, captor.getValue().getEncryptedPrivateKey());
        assertArrayEquals(nonce, captor.getValue().getNonce());
    }

    @Test
    void shouldPersistActiveEnvelopeForDevice() {
        VolumeKeyEnvelopeRepository repository = mock(VolumeKeyEnvelopeRepository.class);
        Directory volume = new Directory();
        Device device = new Device();
        byte[] encryptedKey = {1, 2};

        new VolumeKeyEnvelopeService(repository).createVolumeKeyEnvelope(volume, encryptedKey, device, null);

        ArgumentCaptor<VolumeKeyEnvelope> captor = ArgumentCaptor.forClass(VolumeKeyEnvelope.class);
        verify(repository).save(captor.capture());
        assertSame(volume, captor.getValue().getVolume());
        assertSame(device, captor.getValue().getDevice());
        assertArrayEquals(encryptedKey, captor.getValue().getEncryptedKey());
        assertEquals(ACTIVE, captor.getValue().getStatus());
    }

}
