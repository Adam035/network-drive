package io.github.adam035.networkdrive.domain.service;

import io.github.adam035.networkdrive.domain.exception.DirectoryIsNotVolumeException;
import io.github.adam035.networkdrive.domain.exception.StorageResourceNotFoundException;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.StorageResource;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.DirectoryRepository;
import io.github.adam035.networkdrive.domain.repository.VolumeKeyEnvelopeRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Optional;

@Slf4j
@Service
@AllArgsConstructor
public class DirectoryService {

    private final DirectoryRepository directoryRepository;

    private final VolumeKeyEnvelopeRepository volumeKeyEnvelopeRepository;

    public Directory createDirectory(String path, Directory parentDirectory, User owner) {
        String name = path.substring(path.lastIndexOf('/') + 1);

        Directory directory = new Directory();
        directory.setName(name);
        directory.setPath(path);
        directory.setSize(0L);
        directory.setParentId(parentDirectory != null ? parentDirectory.getId() : null);
        directory.setOwner(owner);

        return directory;
    }

    public Directory createVolume(User user) {
        String path = "/".concat(user.getUsername());
        return createDirectory(path, null, user);
    }

    public Directory getVolume(User user) {
        String path = "/".concat(user.getUsername());
        return directoryRepository.findByPath(path)
                .orElseThrow(() -> new StorageResourceNotFoundException(path));
    }

    public Directory getVolume(StorageResource storageResource) {
        String path = storageResource.getPath();
        int end = path.indexOf('/', 1);
        String volumePath = end == -1 ? path : path.substring(0, end);

        return directoryRepository.findByPath(volumePath)
                .orElseThrow(() -> new StorageResourceNotFoundException(volumePath));
    }

    public boolean isVolume(Directory directory) {
        return directory.getParentId() == null;
    }

    public boolean hasVolumeKey(Directory volume) {
        if (!isVolume(volume)) {
            throw new DirectoryIsNotVolumeException(volume.getId());
        }

        return volumeKeyEnvelopeRepository.countByVolume(volume) > 0;
    }

    public Optional<Directory> findParentDirectoryByPath(String path) {
        String parentDirectoryPath = path.substring(0, path.lastIndexOf('/'));
        return directoryRepository.findByPath(parentDirectoryPath);
    }

    @Transactional
    public void addStorageResource(Directory directory, StorageResource storageResource) {
        long size = storageResource.getSize() == null ? 0L : storageResource.getSize();
        String path = directory.getPath().concat("/").concat(storageResource.getName());

        storageResource.setParentId(directory.getId());
        storageResource.setPath(path);

        updateSize(directory, size);
    }

    @Transactional
    public void updateSize(Directory directory, long size) {
        Directory currentDirectory = directory;

        do {
            currentDirectory.setSize(currentDirectory.getSize() + size);
            directoryRepository.save(currentDirectory);

            if (currentDirectory.getParentId() == null) {
                break;
            }

            currentDirectory = directoryRepository.findById(currentDirectory.getParentId())
                    .orElse(null);
        } while (currentDirectory != null);
    }

}
