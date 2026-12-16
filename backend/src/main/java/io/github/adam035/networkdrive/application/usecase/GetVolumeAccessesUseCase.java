package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.VolumeAccessResult;
import io.github.adam035.networkdrive.application.exception.UnauthorizedException;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.domain.exception.StorageResourceNotFoundException;
import io.github.adam035.networkdrive.domain.exception.UserDoesNotExist;
import io.github.adam035.networkdrive.domain.model.Access;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.DirectoryRepository;
import io.github.adam035.networkdrive.domain.service.AccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

@Component
@RequiredArgsConstructor
public class GetVolumeAccessesUseCase {

    private final AuthUserExtractorPort authUserExtractorPort;

    private final DirectoryRepository directoryRepository;

    private final AccessService accessService;

    @Transactional(readOnly = true)
    public Collection<VolumeAccessResult> getVolumeAccesses(String volumeLabel) {
        User user = authUserExtractorPort.extractUser()
                .orElseThrow(UserDoesNotExist::new);

        String path = "/".concat(volumeLabel);
        Directory volume = directoryRepository.findByPath(path)
                .orElseThrow(() -> new StorageResourceNotFoundException(path));

        if (!volume.getOwner().getId().equals(user.getId())) {
            throw new UnauthorizedException();
        }

        return accessService.getAllAccesses(volume).stream()
                .map(Access::getUser)
                .filter(recipient -> !recipient.getId().equals(user.getId()))
                .map(recipient -> new VolumeAccessResult(recipient.getId(), recipient.getUsername()))
                .toList();
    }

}
