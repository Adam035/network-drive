package io.github.adam035.networkdrive.infrastructure.persistence.repository;

import io.github.adam035.networkdrive.infrastructure.persistence.entity.CredentialEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

@Repository
interface CredentialJpaRepository extends JpaRepository<CredentialEntity, String> {

    List<CredentialEntity> findByUserId(String userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CredentialEntity c where c.userId = :userId order by c.id")
    List<CredentialEntity> findByUserIdForUpdate(@Param("userId") String userId);

    boolean existsByAuthenticatorId(byte[] authenticatorId);

    List<CredentialEntity> findByAuthenticatorId(byte[] credentialId);

    Optional<CredentialEntity> findByAuthenticatorIdAndUserId(byte[] authenticatorId, String userId);

}
