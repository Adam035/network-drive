package io.github.adam035.networkdrive.infrastructure.persistence.repository;

import io.github.adam035.networkdrive.domain.model.DeviceEnrollmentRequest;
import io.github.adam035.networkdrive.domain.repository.DeviceEnrollmentRequestRepository;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.DeviceEnrollmentRequestEntity;
import io.github.adam035.networkdrive.infrastructure.persistence.mapper.DeviceEnrollmentRequestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DeviceEnrollmentRequestDbRepository implements DeviceEnrollmentRequestRepository {

    private final DeviceEnrollmentRequestJpaRepository deviceEnrollmentRequestJpaRepository;

    private final DeviceEnrollmentRequestMapper deviceEnrollmentRequestMapper;

    @Override
    public DeviceEnrollmentRequest save(DeviceEnrollmentRequest deviceEnrollmentRequest) {
        DeviceEnrollmentRequestEntity entity = deviceEnrollmentRequestMapper.mapToEntity(deviceEnrollmentRequest);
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

}
