package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.AccessibleVolumeResult;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.domain.exception.UserDoesNotExist;
import io.github.adam035.networkdrive.domain.model.Access;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.service.AccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

@Component
@RequiredArgsConstructor
public class GetAccessibleVolumesUseCase {

    private final AuthUserExtractorPort authUserExtractorPort;

    private final AccessService accessService;

    @Transactional(readOnly = true)
    public Collection<AccessibleVolumeResult> getAccessibleVolumes() {
        User user = authUserExtractorPort.extractUser()
                .orElseThrow(UserDoesNotExist::new);

        return accessService.getAllAccesses(user).stream()
                .map(Access::getVolume)
                .map(volume -> new AccessibleVolumeResult(
                        volume.getName(),
                        volume.getOwner().getUsername(),
                        volume.getOwner().getId().equals(user.getId())
                ))
                .toList();
    }

}
