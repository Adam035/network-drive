package io.github.adam035.networkdrive.domain.repository;

import io.github.adam035.networkdrive.domain.model.AuthSession;

import java.util.Optional;

public interface AuthSessionRepository {

    AuthSession save(AuthSession authSession);

    Optional<AuthSession> findById(String id);

    Optional<AuthSession> findByIdForUpdate(String id);

}
