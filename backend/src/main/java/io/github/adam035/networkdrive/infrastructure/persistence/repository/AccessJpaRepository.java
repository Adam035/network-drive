package io.github.adam035.networkdrive.infrastructure.persistence.repository;

import io.github.adam035.networkdrive.infrastructure.persistence.entity.AccessEntity;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;

@Repository
public interface AccessJpaRepository extends JpaRepository<AccessEntity, String> {

    boolean existsByUser_IdAndVolume_Id(String userId, String volumeId);

    Collection<AccessEntity> findAllByUser(UserEntity user);

    Collection<AccessEntity> findAllByVolume_Id(String volumeId);

    void deleteByUser_IdAndVolume_Id(String userId, String volumeId);

}
