package io.github.adam035.networkdrive.domain.service;

import io.github.adam035.networkdrive.domain.exception.StorageResourceNotFoundException;
import io.github.adam035.networkdrive.domain.model.Credential;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.AccessRepository;
import io.github.adam035.networkdrive.domain.repository.CredentialRepository;
import io.github.adam035.networkdrive.domain.repository.DirectoryRepository;
import io.github.adam035.networkdrive.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    private final CredentialRepository credentialRepository;

    private final DirectoryRepository directoryRepository;

    private final AccountTierService accountTierService;

    private final DirectoryService directoryService;

    public boolean isRegistrationAllowed(User user) {
        log.info("Checking if user {} is allowed to register", user.getUsername());
        return userRepository.findByUsernameOrEmail(user.getUsername(), user.getEmail())
                .isEmpty();
    }

    public User registerUser(String id, User user, Credential credential) {
        user.setId(id);
        user.setAccountTier(accountTierService.getFreeAccountTier());
        User createdUser = userRepository.save(user);
        credentialRepository.save(credential);
        Directory volume = directoryService.createVolume(user);
        directoryRepository.save(volume);

        return createdUser;
    }

    public Directory getVolume(User user) {
        String path = "/".concat(user.getUsername());
        return directoryRepository.findByPath(path)
                .orElseThrow(() -> new StorageResourceNotFoundException(path));
    }

}
