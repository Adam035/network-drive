package io.github.adam035.networkdrive.domain.repository;

import io.github.adam035.networkdrive.domain.model.RecoveryKey;
import io.github.adam035.networkdrive.domain.model.User;

import java.util.Optional;

public interface RecoveryKeyRepository {

    RecoveryKey save(RecoveryKey recoveryKey);

    Optional<RecoveryKey> findByUser(User user);

}
