package io.github.adam035.networkdrive.infrastructure.persistence.repository;

import io.github.adam035.networkdrive.infrastructure.persistence.entity.DeviceEntity;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;

@Repository
public interface DeviceJpaRepository extends JpaRepository<DeviceEntity, String> {

    long countByUser(UserEntity user);

    Collection<DeviceEntity> findAllByUser_Id(String userId);

}
