package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.exception.UnauthorizedException;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.domain.exception.StorageResourceNotFoundException;
import io.github.adam035.networkdrive.domain.exception.UserDoesNotExist;
import io.github.adam035.networkdrive.domain.model.StorageResource;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.StorageResourceRepository;
import io.github.adam035.networkdrive.domain.service.AccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class UpdateSecurityDescriptorUseCase {

    private final AuthUserExtractorPort authUserExtractorPort;

    private final AccessService accessService;

    private final StorageResourceRepository storageResourceRepository;

    @Transactional
    public void updateSecurityDescriptor(String path, byte[] securityDescriptor) {
        User user = authUserExtractorPort.extractUser()
                .orElseThrow(UserDoesNotExist::new);

        StorageResource storageResource = storageResourceRepository.findByPath(path)
                .orElseThrow(() -> new StorageResourceNotFoundException(path));

        if (!accessService.canAccess(storageResource, user)) {
            throw new UnauthorizedException();
        }

        storageResourceRepository.updateSecurityDescriptor(storageResource.getId(), securityDescriptor);
        log.info("Updated security descriptor for storage resource {}", storageResource.getId());
    }

}
