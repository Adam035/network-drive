package io.github.adam035.networkdrive.domain.repository;
import io.github.adam035.networkdrive.domain.model.DeviceEnrollmentRequest;

import java.util.Collection;
import java.util.Optional;

public interface DeviceEnrollmentRequestRepository {

    DeviceEnrollmentRequest save(DeviceEnrollmentRequest deviceEnrollmentRequest);

    Optional<DeviceEnrollmentRequest> findById(String id);

    Optional<DeviceEnrollmentRequest> findByIdForUpdate(String id);

    Collection<DeviceEnrollmentRequest> findAccessibleVolumes(
            String userId,
            DeviceEnrollmentRequest.Status status
    );

}
