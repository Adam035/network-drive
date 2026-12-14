package io.github.adam035.networkdrive.domain.repository;

import io.github.adam035.networkdrive.domain.model.Access;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.User;

import java.util.Collection;
import java.util.Optional;

public interface AccessRepository {

    Access save(Access access);

    Optional<Access> findByUserAndVolume(User user, Directory volume);

    Collection<Access> findAllByUser(User user);

}
