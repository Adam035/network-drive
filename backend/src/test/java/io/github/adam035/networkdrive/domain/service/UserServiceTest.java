package io.github.adam035.networkdrive.domain.service;

import io.github.adam035.networkdrive.domain.model.Access;
import io.github.adam035.networkdrive.domain.model.AccountTier;
import io.github.adam035.networkdrive.domain.model.Credential;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.AccessRepository;
import io.github.adam035.networkdrive.domain.repository.CredentialRepository;
import io.github.adam035.networkdrive.domain.repository.DirectoryRepository;
import io.github.adam035.networkdrive.domain.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceTest {

    @Test
    void shouldCreateOwnerAccessAfterSavingUserAndVolume() {
        UserRepository users = mock(UserRepository.class);
        CredentialRepository credentials = mock(CredentialRepository.class);
        DirectoryRepository directories = mock(DirectoryRepository.class);
        AccessRepository accesses = mock(AccessRepository.class);
        AccountTierService tiers = mock(AccountTierService.class);
        DirectoryService directoryService = mock(DirectoryService.class);
        UserService service = new UserService(users, credentials, directories, accesses, tiers, directoryService);
        User user = new User();
        Credential credential = new Credential();
        Directory volume = new Directory();
        AccountTier tier = new AccountTier();
        when(tiers.getFreeAccountTier()).thenReturn(tier);
        when(users.save(user)).thenReturn(user);
        when(directoryService.createVolume(user)).thenReturn(volume);
        when(directories.save(volume)).thenReturn(volume);

        User created = service.registerUser("user-1", user, credential);

        assertSame(user, created);
        assertEquals("user-1", created.getId());
        assertSame(tier, created.getAccountTier());
        verify(credentials).save(credential);
        ArgumentCaptor<Access> captor = ArgumentCaptor.forClass(Access.class);
        verify(accesses).save(captor.capture());
        assertSame(user, captor.getValue().getUser());
        assertSame(volume, captor.getValue().getVolume());
    }

}
