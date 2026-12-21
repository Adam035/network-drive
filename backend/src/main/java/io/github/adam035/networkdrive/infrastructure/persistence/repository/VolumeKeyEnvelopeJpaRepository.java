package io.github.adam035.networkdrive.infrastructure.persistence.repository;

import io.github.adam035.networkdrive.infrastructure.persistence.entity.DirectoryEntity;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.DeviceEntity;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.VolumeKeyEnvelopeEntity;
import io.github.adam035.networkdrive.domain.model.VolumeKeyEnvelope;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
interface VolumeKeyEnvelopeJpaRepository extends JpaRepository<VolumeKeyEnvelopeEntity, String> {

    long countByVolume(DirectoryEntity volume);

    Optional<VolumeKeyEnvelopeEntity> findByVolumeAndDeviceAndStatus(
            DirectoryEntity volume,
            DeviceEntity device,
            VolumeKeyEnvelope.Status status
    );

    @Modifying
    @Query("""
        update VolumeKeyEnvelopeEntity e
        set e.status = :retired
        where e.volume.id = :volumeId
          and e.status = :active
          and e.device.id in (
              select d.id from DeviceEntity d where d.user.id = :userId
          )
        """)
    void retireActiveForUser(
            @Param("userId") String userId,
            @Param("volumeId") String volumeId,
            @Param("active") VolumeKeyEnvelope.Status active,
            @Param("retired") VolumeKeyEnvelope.Status retired
    );

}
