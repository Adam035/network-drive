package io.github.adam035.networkdrive.infrastructure.persistence.repository;

import io.github.adam035.networkdrive.domain.model.Access;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.AccessRepository;
import io.github.adam035.networkdrive.infrastructure.persistence.mapper.AccessMapper;
import io.github.adam035.networkdrive.infrastructure.persistence.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Component
@RequiredArgsConstructor
public class AccessDbRepository implements AccessRepository {

    private final AccessJpaRepository accessJpaRepository;

    private final AccessMapper accessMapper;

    private final UserMapper userMapper;

    @Override
    public Access save(Access access) {
        return accessMapper.mapToModel(accessJpaRepository.save(accessMapper.mapToEntity(access)));
    }

    @Override
    public boolean existsByUserIdAndVolumeId(String userId, String volumeId) {
        return accessJpaRepository.existsByUser_IdAndVolume_Id(userId, volumeId);
    }

    @Override
    public Collection<Access> findAllByUser(User user) {
        return accessJpaRepository.findAllByUser(userMapper.mapToEntity(user))
                .stream()
                .map(accessMapper::mapToModel)
                .toList();
    }

}
