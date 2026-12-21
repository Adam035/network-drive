package io.github.adam035.networkdrive.infrastructure.persistence.repository;

import com.yubico.webauthn.RegisteredCredential;
import com.yubico.webauthn.data.*;
import io.github.adam035.networkdrive.domain.model.Credential;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.CredentialRepository;
import io.github.adam035.networkdrive.domain.repository.UserRepository;
import io.github.adam035.networkdrive.infrastructure.persistence.entity.CredentialEntity;
import io.github.adam035.networkdrive.infrastructure.persistence.mapper.CredentialMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
class CredentialDbRepository implements CredentialRepository, com.yubico.webauthn.CredentialRepository {

    private final CredentialJpaRepository credentialJpaRepository;

    private final CredentialMapper credentialMapper;

    private final UserRepository userRepository;

    @Override
    public Credential save(Credential credential) {
        CredentialEntity credentialEntity = credentialMapper.mapToEntity(credential);
        return credentialMapper.mapToModel(credentialJpaRepository.save(credentialEntity));
    }

    @Override
    public Collection<Credential> findByUserId(String userId) {
        return credentialJpaRepository.findByUserId(userId).stream()
                .map(credentialMapper::mapToModel)
                .toList();
    }

    @Override
    public Collection<Credential> findByUserIdForUpdate(String userId) {
        return credentialJpaRepository.findByUserIdForUpdate(userId).stream()
                .map(credentialMapper::mapToModel)
                .toList();
    }

    @Override
    public boolean existsByAuthenticatorId(byte[] authenticatorId) {
        return credentialJpaRepository.existsByAuthenticatorId(authenticatorId);
    }

    @Override
    public void delete(Credential credential) {
        credentialJpaRepository.deleteById(credential.getId());
    }

    @Override
    public Set<PublicKeyCredentialDescriptor> getCredentialIdsForUsername(String username) {
        return userRepository.findByUsername(username)
                .map(user -> credentialJpaRepository.findByUserId(user.getId()).stream()
                        .map(credential -> PublicKeyCredentialDescriptor.builder()
                                .id(new ByteArray(credential.getAuthenticatorId()))
                                .type(PublicKeyCredentialType.PUBLIC_KEY)
                                .build()
                        )
                        .collect(Collectors.toSet())
                )
                .orElse(Set.of());
    }

    @Override
    public Optional<ByteArray> getUserHandleForUsername(String username) {
        return userRepository.findByUsername(username)
                .map(user -> new ByteArray(user.getId().getBytes()));
    }

    @Override
    public Optional<String> getUsernameForUserHandle(ByteArray userId) {
        return userRepository.findById(new String(userId.getBytes(), StandardCharsets.UTF_8))
                .map(User::getUsername);
    }

    @Override
    public Optional<RegisteredCredential> lookup(ByteArray authenticatorId, ByteArray userId) {
        String decodedUserId = new String(userId.getBytes(), StandardCharsets.UTF_8);
        return credentialJpaRepository
                .findByAuthenticatorIdAndUserId(authenticatorId.getBytes(), decodedUserId)
                .map(credentialMapper::mapToRegisteredCredential);
    }

    @Override
    public Set<RegisteredCredential> lookupAll(ByteArray authenticatorId) {
        return credentialJpaRepository.findByAuthenticatorId(authenticatorId.getBytes()).stream()
                .map(credentialMapper::mapToRegisteredCredential)
                .collect(Collectors.toSet());
    }

}
