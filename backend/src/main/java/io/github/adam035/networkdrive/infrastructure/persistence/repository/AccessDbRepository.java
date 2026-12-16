package io.github.adam035.networkdrive.infrastructure.persistence.repository;

import io.github.adam035.networkdrive.domain.model.Access;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.repository.AccessRepository;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.AccessEntity;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.DirectoryEntity;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.UserEntity;
import io.github.adam035.networkdrive.infrastructure.persistence.mapper.AccessMapper;
import io.github.adam035.networkdrive.infrastructure.persistence.mapper.UserMapper;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Component
@RequiredArgsConstructor
public class AccessDbRepository implements AccessRepository {

    private final AccessJpaRepository accessJpaRepository;

    private final AccessMapper accessMapper;

    private final UserMapper userMapper;

    private final EntityManager entityManager;

    @Override
    public Access save(Access access) {
        AccessEntity entity = accessMapper.mapToEntity(access);
        entity.setUser(entityManager.getReference(UserEntity.class, access.getUser().getId()));
        entity.setVolume(entityManager.getReference(DirectoryEntity.class, access.getVolume().getId()));
        return accessMapper.mapToModel(accessJpaRepository.save(entity));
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

    @Override
    public Collection<Access> findAllByVolume(Directory volume) {
        return accessJpaRepository.findAllByVolume_Id(volume.getId()).stream()
                .map(accessMapper::mapToModel)
                .toList();
    }

    @Override
    public void deleteByUserIdAndVolumeId(String userId, String volumeId) {
        accessJpaRepository.deleteByUser_IdAndVolume_Id(userId, volumeId);
    }

}
