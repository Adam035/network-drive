package io.github.adam035.networkdrive.infrastructure.persistence.repository;

import io.github.adam035.networkdrive.domain.model.Access;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.AccessRepository;
import io.github.adam035.networkdrive.infrastructure.persistence.mapper.AccessMapper;
import io.github.adam035.networkdrive.infrastructure.persistence.mapper.DirectoryMapper;
import io.github.adam035.networkdrive.infrastructure.persistence.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AccessDbRepository implements AccessRepository {

    private final AccessJpaRepository accessJpaRepository;

    private final AccessMapper accessMapper;

    private final UserMapper userMapper;

    private final DirectoryMapper directoryMapper;

    @Override
    public Access save(Access access) {
        return accessMapper.mapToModel(accessJpaRepository.save(accessMapper.mapToEntity(access)));
    }

    @Override
    public Optional<Access> findByUserAndVolume(User user, Directory volume) {
        return accessJpaRepository.findByUserAndVolume(
                userMapper.mapToEntity(user),
                directoryMapper.mapToEntity(volume)
        ).map(accessMapper::mapToModel);
    }

    @Override
    public Collection<Access> findAllByUser(User user) {
        return accessJpaRepository.findAllByUser(userMapper.mapToEntity(user))
                .stream()
                .map(accessMapper::mapToModel)
                .toList();
    }

}
