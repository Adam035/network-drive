package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.exception.UnauthorizedException;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.domain.exception.DirectoryIsNotVolumeException;
import io.github.adam035.networkdrive.domain.exception.StorageResourceNotFoundException;
import io.github.adam035.networkdrive.domain.exception.UserDoesNotExist;
import io.github.adam035.networkdrive.domain.exception.UserNotFoundException;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.DirectoryRepository;
import io.github.adam035.networkdrive.domain.repository.UserRepository;
import io.github.adam035.networkdrive.domain.service.AccessService;
import io.github.adam035.networkdrive.domain.service.DeviceService;
import io.github.adam035.networkdrive.domain.service.DirectoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class GrantVolumeAccessUseCase {

    private final AuthUserExtractorPort authUserExtractorPort;

    private final DirectoryRepository directoryRepository;

    private final UserRepository userRepository;

    private final DirectoryService directoryService;

    private final AccessService accessService;

    private final DeviceService deviceService;

    @Transactional
    public void grantVolumeAccess(String volumeLabel, String userId) {
        User user = authUserExtractorPort.extractUser()
                .orElseThrow(UserDoesNotExist::new);

        String path = "/".concat(volumeLabel);
        Directory volume = directoryRepository.findByPath(path)
                .orElseThrow(() -> new StorageResourceNotFoundException(path));

        if (!directoryService.isVolume(volume)) {
            throw new DirectoryIsNotVolumeException(volume.getId());
        }

        if (!volume.getOwner().getId().equals(user.getId())) {
            throw new UnauthorizedException();
        }

        User recipient = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        if (recipient.getId().equals(user.getId())) {
            return;
        }

        accessService.grantAccess(recipient, volume);
        deviceService.getDevices(recipient)
                .forEach(device -> deviceService.requestEnrollmentIfNeeded(device, volume));

        log.info("Granted access to volume {} for user {}", volume.getId(), recipient.getId());
    }

}
