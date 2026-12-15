package io.github.adam035.networkdrive.infrastructure.persistence.repository;

import io.github.adam035.networkdrive.domain.model.RecoveryKey;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.RecoveryKeyRepository;
import io.github.adam035.networkdrive.infrastructure.persistence.mapper.RecoveryKeyMapper;
import io.github.adam035.networkdrive.infrastructure.persistence.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RecoveryKeyDbRepository implements RecoveryKeyRepository {

    private final RecoveryKeyJpaRepository recoveryKeyJpaRepository;

    private final RecoveryKeyMapper recoveryKeyMapper;

    private final UserMapper userMapper;

    @Override
    public RecoveryKey save(RecoveryKey recoveryKey) {
        return recoveryKeyMapper.mapToModel(recoveryKeyJpaRepository.saveAndFlush(recoveryKeyMapper.mapToEntity(recoveryKey)));
    }

    @Override
    public Optional<RecoveryKey> findByUser(User user) {
        return recoveryKeyJpaRepository.findByUser(userMapper.mapToEntity(user))
                .map(recoveryKeyMapper::mapToModel);
    }

}
