package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.UpdateUserCommand;
import io.github.adam035.networkdrive.application.exception.UnauthorizedException;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.domain.model.AccountTier;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.AccountTierRepository;
import io.github.adam035.networkdrive.domain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AccountMutationsTest {

    private UserRepository users;

    private AuthUserExtractorPort extractor;

    private AccountTierRepository tiers;

    private UpdateUserUseCase useCase;

    private User user;

    @BeforeEach
    void setUp() {
        users = mock(UserRepository.class);
        extractor = mock(AuthUserExtractorPort.class);
        tiers = mock(AccountTierRepository.class);
        useCase = new UpdateUserUseCase(users, extractor, tiers);
        user = new User();
        user.setId("user-1");
        user.setUsername("alice");
        when(extractor.extractUser()).thenReturn(Optional.of(user));
    }

    @ParameterizedTest
    @CsvSource({"user-2", "user-3"})
    void shouldRejectUpdatingAnotherUsersAccount(String requestedId) {
        assertThrows(UnauthorizedException.class,
                () -> useCase.updateUser(new UpdateUserCommand(requestedId, "new", null, null)));

        verify(users, never()).save(user);
    }

    @Test
    void shouldUpdateCurrentUsersAccountFields() {
        AccountTier tier = new AccountTier();
        when(tiers.findByName("Premium")).thenReturn(Optional.of(tier));
        when(users.save(user)).thenReturn(user);

        User result = useCase.updateUser(new UpdateUserCommand(
                "user-1", "new-name", "new@example.com", "Premium"));

        assertSame(user, result);
        assertEquals("new-name", user.getUsername());
        assertEquals("new@example.com", user.getEmail());
        assertSame(tier, user.getAccountTier());
    }

}
