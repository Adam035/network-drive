package io.github.adam035.networkdrive.infrastructure.persistence.repository;

import io.github.adam035.networkdrive.infrastructure.persistence.entity.RecoveryKeyEntity;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RecoveryKeyJpaRepository extends JpaRepository<RecoveryKeyEntity, String> {

    Optional<RecoveryKeyEntity> findByUser(UserEntity user);

}
