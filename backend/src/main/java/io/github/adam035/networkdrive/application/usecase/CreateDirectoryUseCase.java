package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.exception.StorageResourceAlreadyExistsException;
import io.github.adam035.networkdrive.application.exception.UnauthorizedException;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.domain.exception.StorageResourceNotFoundException;
import io.github.adam035.networkdrive.domain.exception.UserDoesNotExist;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.DirectoryRepository;
import io.github.adam035.networkdrive.domain.service.DirectoryService;
import io.github.adam035.networkdrive.domain.service.AccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class CreateDirectoryUseCase {

    private final AuthUserExtractorPort authUserExtractorPort;

    private final AccessService accessService;

    private final DirectoryRepository directoryRepository;

    private final DirectoryService directoryService;

    public Directory createDirectory(String path) {
        directoryRepository.findByPath(path).ifPresent(directory -> {
                throw new StorageResourceAlreadyExistsException(path);
            });

        User user = authUserExtractorPort.extractUser()
                .orElseThrow(UserDoesNotExist::new);

        Directory parentDirectory = directoryService.findParentDirectoryByPath(path)
                .orElseThrow(() -> new StorageResourceNotFoundException(path));

        if (!accessService.canAccess(parentDirectory, user)) {
            throw new UnauthorizedException();
        }

        Directory saved = directoryRepository.save(directoryService.createDirectory(path, parentDirectory, user));
        log.info("Created directory {} in parent {}", saved.getId(), parentDirectory.getId());
        return saved;
    }

}
