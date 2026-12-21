package io.github.adam035.networkdrive.infrastructure.persistence.repository;

import io.github.adam035.networkdrive.domain.model.Device;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.DeviceRepository;
import io.github.adam035.networkdrive.infrastructure.persistence.mapper.DeviceMapper;
import io.github.adam035.networkdrive.infrastructure.persistence.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Collection;

@Component
@RequiredArgsConstructor
public class DeviceDbRepository implements DeviceRepository {

    private final DeviceJpaRepository deviceJpaRepository;

    private final DeviceMapper deviceMapper;

    private final UserMapper userMapper;

    @Override
    public Device save(Device device) {
        return deviceMapper.mapToModel(deviceJpaRepository.saveAndFlush(deviceMapper.mapToEntity(device)));
    }

    @Override
    public Optional<Device> findById(String id) {
        return deviceJpaRepository.findById(id)
                .map(deviceMapper::mapToModel);
    }

    @Override
    public long countByUser(User user) {
        return deviceJpaRepository.countByUser(userMapper.mapToEntity(user));
    }

    @Override
    public Collection<Device> findAllByUserId(String userId) {
        return deviceJpaRepository.findAllByUser_Id(userId).stream()
                .map(deviceMapper::mapToModel)
                .toList();
    }

}
