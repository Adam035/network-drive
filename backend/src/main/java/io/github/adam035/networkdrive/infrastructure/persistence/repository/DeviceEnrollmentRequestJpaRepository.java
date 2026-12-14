package io.github.adam035.networkdrive.infrastructure.persistence.repository;

import io.github.adam035.networkdrive.domain.model.DeviceEnrollmentRequest;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.DeviceEnrollmentRequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;

@Repository
interface DeviceEnrollmentRequestJpaRepository extends JpaRepository<DeviceEnrollmentRequestEntity, String> {

    @Query("""
        select r
        from DeviceEnrollmentRequestEntity r
        where r.status = :status
          and exists (
              select 1
              from AccessEntity a
              where a.user.id = :userId
                and a.volume.id = r.volume.id
          )
        """)
    Collection<DeviceEnrollmentRequestEntity> findAccessibleVolumes(
            @Param("userId") String userId,
            @Param("status") DeviceEnrollmentRequest.Status status
    );

}
