package io.github.adam035.networkdrive.domain.service;

import io.github.adam035.networkdrive.domain.model.RecoveryKey;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.RecoveryKeyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RecoveryKeyService {

    private final RecoveryKeyRepository recoveryKeyRepository;

    public RecoveryKey createRecoveryKey(User user, byte[] publicKey, byte[] encryptedPrivateKey, byte[] nonce) {
        RecoveryKey recoveryKey = new RecoveryKey();
        recoveryKey.setUser(user);
        recoveryKey.setPublicKey(publicKey);
        recoveryKey.setEncryptedPrivateKey(encryptedPrivateKey);
        recoveryKey.setNonce(nonce);

        return recoveryKeyRepository.save(recoveryKey);
    }

}
