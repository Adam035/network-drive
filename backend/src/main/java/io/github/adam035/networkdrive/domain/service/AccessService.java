package io.github.adam035.networkdrive.domain.service;

import io.github.adam035.networkdrive.domain.model.Access;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.StorageResource;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.AccessRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccessService {

    private final AccessRepository accessRepository;

    private final DirectoryService directoryService;

    public boolean canAccess(StorageResource storageResource, User user) {
        Directory volume = directoryService.getVolume(storageResource);
        boolean result = accessRepository.existsByUserIdAndVolumeId(user.getId(), volume.getId());

        log.info("User {} can access storage resource {}: {}", user.getId(), storageResource.getId(), result);

        return result;
    }

    public Collection<Access> getAllAccesses(User user) {
        return accessRepository.findAllByUser(user);
    }

    public Collection<Access> getAllAccesses(Directory volume) {
        return accessRepository.findAllByVolume(volume);
    }

    public void grantAccess(User user, Directory volume) {
        if (accessRepository.existsByUserIdAndVolumeId(user.getId(), volume.getId())) {
            return;
        }

        Access access = new Access();
        access.setUser(user);
        access.setVolume(volume);
        accessRepository.save(access);
    }

    public void revokeAccess(User user, Directory volume) {
        accessRepository.deleteByUserIdAndVolumeId(user.getId(), volume.getId());
    }

}
