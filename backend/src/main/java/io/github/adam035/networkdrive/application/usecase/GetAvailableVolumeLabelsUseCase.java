package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.domain.exception.UserDoesNotExist;
import io.github.adam035.networkdrive.domain.model.Access;
import io.github.adam035.networkdrive.domain.model.StorageResource;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.service.AccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class GetAvailableVolumeLabelsUseCase {

    private final AuthUserExtractorPort authUserExtractorPort;

    private final AccessService accessService;

    public Set<String> getAvailableVolumeLabels() {
        User user = authUserExtractorPort.extractUser()
                .orElseThrow(UserDoesNotExist::new);

        Set<String> volumeLabels = accessService.getAllAccesses(user).stream()
                .map(Access::getVolume)
                .map(StorageResource::getName)
                .collect(Collectors.toSet());

        log.info("Found {} accessible volumes for user {}", volumeLabels.size(), user.getId());
        return volumeLabels;
    }

}
