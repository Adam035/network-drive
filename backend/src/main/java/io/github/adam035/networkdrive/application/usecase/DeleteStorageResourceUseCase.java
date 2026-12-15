package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.exception.UnauthorizedException;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.application.port.StoragePort;
import io.github.adam035.networkdrive.domain.exception.StorageResourceNotFoundException;
import io.github.adam035.networkdrive.domain.exception.UserDoesNotExist;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.File;
import io.github.adam035.networkdrive.domain.model.StorageResource;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.DirectoryRepository;
import io.github.adam035.networkdrive.domain.repository.FileRepository;
import io.github.adam035.networkdrive.domain.repository.StorageResourceRepository;
import io.github.adam035.networkdrive.domain.service.AccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static io.github.adam035.networkdrive.domain.model.StorageResource.Type.FILE;

@Component
@RequiredArgsConstructor
@Slf4j
public class DeleteStorageResourceUseCase {

    private final StorageResourceRepository storageResourceRepository;

    private final FileRepository fileRepository;

    private final DirectoryRepository directoryRepository;

    private final StoragePort storagePort;

    private final AuthUserExtractorPort authUserExtractorPort;

    private final AccessService accessService;

    @Transactional
    public void deleteStorageResource(String path) {
        StorageResource storageResource = storageResourceRepository.findByPath(path)
                .orElseThrow(() -> new StorageResourceNotFoundException(path));

        User user = authUserExtractorPort.extractUser()
                .orElseThrow(UserDoesNotExist::new);

        if (!accessService.canAccess(storageResource, user)) {
            throw new UnauthorizedException();
        }

        if (storageResource.getType().equals(FILE)) {
            fileRepository.findById(storageResource.getId())
                    .ifPresent(file -> {
                        deleteFiles(List.of(file));
                        log.info("Deleted file {}", file.getId());
                    });

            return;
        }

        directoryRepository.findById(storageResource.getId())
                .ifPresent(directory -> {
                    deleteDirectory(directory);
                    log.info("Deleted directory {}", directory.getId());
                });
    }

    @Transactional
    protected void deleteFiles(List<File> files) {
        List<String> ids = files.stream()
                .map(File::getId)
                .toList();

        files.forEach(file -> storagePort.deleteFileChunks(file.getStorageKey()));
        fileRepository.deleteAllById(ids);
    }

    @Transactional
    protected void deleteDirectory(Directory directory) {
        directoryRepository.findAllByParent(directory)
                .forEach(this::deleteDirectory);

        List<File> files = fileRepository.findAllByParent(directory);
        deleteFiles(files);

        directoryRepository.deleteById(directory.getId());
    }

}
