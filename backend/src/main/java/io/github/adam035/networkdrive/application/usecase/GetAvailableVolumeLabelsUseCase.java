package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.domain.exception.UserDoesNotExist;
import io.github.adam035.networkdrive.domain.model.Access;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.service.AccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class GetAvailableVolumeLabelsUseCase {

    private final AuthUserExtractorPort authUserExtractorPort;

    private final AccessService accessService;

    public Set<String> getAvailableVolumeLabels() {
        User user = authUserExtractorPort.extractUser()
                .orElseThrow(UserDoesNotExist::new);

        Set<String> availableVolumeLabels = accessService.getAllAccesses(user).stream()
                .map(Access::getVolume)
                .map(volume -> volume.getName())
                .collect(Collectors.toSet());

        availableVolumeLabels.add(user.getUsername());

        return availableVolumeLabels;
    }

}
