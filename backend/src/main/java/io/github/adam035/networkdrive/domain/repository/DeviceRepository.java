package io.github.adam035.networkdrive.domain.repository;

import io.github.adam035.networkdrive.domain.model.Device;
import io.github.adam035.networkdrive.domain.model.User;

import java.util.Optional;
import java.util.Collection;

public interface DeviceRepository {

    Device save(Device device);

    Optional<Device> findById(String id);

    long countByUser(User user);

    Collection<Device> findAllByUserId(String userId);

}
