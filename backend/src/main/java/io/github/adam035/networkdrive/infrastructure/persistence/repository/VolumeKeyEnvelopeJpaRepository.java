package io.github.adam035.networkdrive.infrastructure.persistence.repository;

import io.github.adam035.networkdrive.infrastructure.persistence.entity.DirectoryEntity;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.VolumeKeyEnvelopeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
interface VolumeKeyEnvelopeJpaRepository extends JpaRepository<VolumeKeyEnvelopeEntity, String> {

    long countByVolume(DirectoryEntity volume);

}
