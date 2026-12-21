package io.github.adam035.networkdrive.infrastructure.persistence.repository;

import io.github.adam035.networkdrive.domain.model.DeviceEnrollmentRequest;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.DeviceEnrollmentRequestEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;

@Repository
interface DeviceEnrollmentRequestJpaRepository extends JpaRepository<DeviceEnrollmentRequestEntity, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from DeviceEnrollmentRequestEntity r where r.id = :id")
    Optional<DeviceEnrollmentRequestEntity> findByIdForUpdate(@Param("id") String id);

    @Query("""
        select r
        from DeviceEnrollmentRequestEntity r
        where r.status = :status
          and (
              r.volume.owner.id = :userId
              or exists (
                  select 1
                  from AccessEntity a
                  where a.user.id = :userId
                    and a.volume.id = r.volume.id
              )
          )
        """)
    Collection<DeviceEnrollmentRequestEntity> findAccessibleVolumes(
            @Param("userId") String userId,
            @Param("status") DeviceEnrollmentRequest.Status status
    );

    Optional<DeviceEnrollmentRequestEntity> findFirstByDevice_IdAndVolume_IdAndStatusOrderByCreatedAtDesc(
            String deviceId,
            String volumeId,
            DeviceEnrollmentRequest.Status status
    );

    @Modifying
    @Query("""
        update DeviceEnrollmentRequestEntity r
        set r.status = :canceled
        where r.volume.id = :volumeId
          and r.status = :pending
          and r.device.id in (
              select d.id from DeviceEntity d where d.user.id = :userId
          )
        """)
    void cancelPendingForUser(
            @Param("userId") String userId,
            @Param("volumeId") String volumeId,
            @Param("pending") DeviceEnrollmentRequest.Status pending,
            @Param("canceled") DeviceEnrollmentRequest.Status canceled
    );

}
