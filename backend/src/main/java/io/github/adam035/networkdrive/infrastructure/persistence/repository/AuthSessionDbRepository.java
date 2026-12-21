package io.github.adam035.networkdrive.infrastructure.persistence.repository;

import io.github.adam035.networkdrive.domain.model.AuthSession;
import io.github.adam035.networkdrive.domain.repository.AuthSessionRepository;
import io.github.adam035.networkdrive.infrastructure.persistence.mapper.AuthSessionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
class AuthSessionDbRepository implements AuthSessionRepository {

    private final AuthSessionJpaRepository authSessionJpaRepository;

    private final AuthSessionMapper authSessionMapper;

    @Override
    public AuthSession save(AuthSession authSession) {
        return authSessionMapper.mapToModel(authSessionJpaRepository.save(authSessionMapper.mapToEntity(authSession)));
    }

    @Override
    public Optional<AuthSession> findById(String id) {
        return authSessionJpaRepository.findById(id).map(authSessionMapper::mapToModel);
    }

    @Override
    public Optional<AuthSession> findByIdForUpdate(String id) {
        return authSessionJpaRepository.findByIdForUpdate(id).map(authSessionMapper::mapToModel);
    }

}
