package io.github.adam035.networkdrive.domain.repository;

import io.github.adam035.networkdrive.domain.model.Credential;

import java.util.Collection;

public interface CredentialRepository {

    Credential save(Credential credential);

    Collection<Credential> findByUserId(String userId);

    Collection<Credential> findByUserIdForUpdate(String userId);

    boolean existsByAuthenticatorId(byte[] authenticatorId);

    void delete(Credential credential);

}
