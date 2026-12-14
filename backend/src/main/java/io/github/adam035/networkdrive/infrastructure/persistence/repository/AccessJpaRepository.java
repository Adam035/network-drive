package io.github.adam035.networkdrive.infrastructure.persistence.repository;

import io.github.adam035.networkdrive.infrastructure.persistence.entity.AccessEntity;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.DirectoryEntity;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;

@Repository
public interface AccessJpaRepository extends JpaRepository<AccessEntity, String> {

    Optional<AccessEntity> findByUserAndVolume(UserEntity user, DirectoryEntity volume);

    Collection<AccessEntity> findAllByUser(UserEntity user);

}
