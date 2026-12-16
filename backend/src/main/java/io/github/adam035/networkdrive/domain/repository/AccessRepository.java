package io.github.adam035.networkdrive.domain.repository;

import io.github.adam035.networkdrive.domain.model.Access;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.model.Directory;

import java.util.Collection;

public interface AccessRepository {

    Access save(Access access);

    boolean existsByUserIdAndVolumeId(String userId, String volumeId);

    Collection<Access> findAllByUser(User user);

    Collection<Access> findAllByVolume(Directory volume);

    void deleteByUserIdAndVolumeId(String userId, String volumeId);

}
