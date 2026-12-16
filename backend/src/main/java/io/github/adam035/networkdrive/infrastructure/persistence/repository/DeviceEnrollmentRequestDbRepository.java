package io.github.adam035.networkdrive.infrastructure.persistence.repository;

import io.github.adam035.networkdrive.domain.model.DeviceEnrollmentRequest;
import io.github.adam035.networkdrive.domain.repository.DeviceEnrollmentRequestRepository;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.DeviceEnrollmentRequestEntity;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.DeviceEntity;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.DirectoryEntity;
import io.github.adam035.networkdrive.infrastructure.persistence.mapper.DeviceEnrollmentRequestMapper;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Optional;

import static io.github.adam035.networkdrive.domain.model.DeviceEnrollmentRequest.Status.CANCELED;
import static io.github.adam035.networkdrive.domain.model.DeviceEnrollmentRequest.Status.PENDING;

@Component
@RequiredArgsConstructor
public class DeviceEnrollmentRequestDbRepository implements DeviceEnrollmentRequestRepository {

    private final DeviceEnrollmentRequestJpaRepository deviceEnrollmentRequestJpaRepository;

    private final DeviceEnrollmentRequestMapper deviceEnrollmentRequestMapper;

    private final EntityManager entityManager;

    @Override
    public DeviceEnrollmentRequest save(DeviceEnrollmentRequest deviceEnrollmentRequest) {
        DeviceEnrollmentRequestEntity entity = deviceEnrollmentRequestMapper.mapToEntity(deviceEnrollmentRequest);
        entity.setDevice(entityManager.getReference(DeviceEntity.class, deviceEnrollmentRequest.getDevice().getId()));
        entity.setVolume(entityManager.getReference(DirectoryEntity.class, deviceEnrollmentRequest.getVolume().getId()));
        DeviceEnrollmentRequestEntity savedEntity = deviceEnrollmentRequestJpaRepository.save(entity);
        return deviceEnrollmentRequestMapper.mapToModel(savedEntity);
    }

    @Override
    public Optional<DeviceEnrollmentRequest> findById(String id) {
        return deviceEnrollmentRequestJpaRepository.findById(id)
                .map(deviceEnrollmentRequestMapper::mapToModel);
    }

    @Override
    public Optional<DeviceEnrollmentRequest> findByIdForUpdate(String id) {
        return deviceEnrollmentRequestJpaRepository.findByIdForUpdate(id)
                .map(deviceEnrollmentRequestMapper::mapToModel);
    }

    @Override
    public Collection<DeviceEnrollmentRequest> findAccessibleVolumes(
            String userId,
            DeviceEnrollmentRequest.Status status
    ) {
        return deviceEnrollmentRequestJpaRepository.findAccessibleVolumes(userId, status).stream()
                .map(deviceEnrollmentRequestMapper::mapToModel)
                .toList();
    }

    @Override
    public Optional<DeviceEnrollmentRequest> findPendingForDeviceAndVolume(String deviceId, String volumeId) {
        return deviceEnrollmentRequestJpaRepository.findFirstByDevice_IdAndVolume_IdAndStatusOrderByCreatedAtDesc(
                deviceId, volumeId, PENDING
        ).map(deviceEnrollmentRequestMapper::mapToModel);
    }

    @Override
    public void cancelPendingForUser(String userId, String volumeId) {
        deviceEnrollmentRequestJpaRepository.cancelPendingForUser(userId, volumeId, PENDING, CANCELED);
    }

}
