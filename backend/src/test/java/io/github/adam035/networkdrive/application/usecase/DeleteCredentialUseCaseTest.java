package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.exception.CannotDeleteLastCredentialException;
import io.github.adam035.networkdrive.application.exception.CredentialNotFoundException;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.domain.model.Credential;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.CredentialRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DeleteCredentialUseCaseTest {

    private AuthUserExtractorPort userExtractor;

    private CredentialRepository repository;

    private DeleteCredentialUseCase useCase;

    @BeforeEach
    void setUp() {
        userExtractor = mock(AuthUserExtractorPort.class);
        repository = mock(CredentialRepository.class);
        useCase = new DeleteCredentialUseCase(userExtractor, repository);
        User user = new User();
        user.setId("user-1");
        when(userExtractor.extractUser()).thenReturn(Optional.of(user));
    }

    @Test
    void shouldDeleteCredentialWhenAnotherCredentialExists() {
        Credential target = credential("credential-1");
        when(repository.findByUserIdForUpdate("user-1"))
                .thenReturn(List.of(target, credential("credential-2")));

        useCase.deleteCredential("credential-1");

        verify(repository).delete(target);
    }

    @ParameterizedTest
    @CsvSource({
            "credential-1, true",
            "credential-2, false"
    })
    void shouldRejectDeletingCredentialWhenLastOrOutsideCurrentUser(String storedId, boolean matches) {
        Credential stored = credential(storedId);
        when(repository.findByUserIdForUpdate("user-1")).thenReturn(List.of(stored));
        Class<? extends RuntimeException> expectedException = matches
                ? CannotDeleteLastCredentialException.class
                : CredentialNotFoundException.class;

        assertThrows(expectedException, () -> useCase.deleteCredential("credential-1"));

        verify(repository, never()).delete(stored);
    }

    private Credential credential(String id) {
        Credential credential = new Credential();
        credential.setId(id);
        return credential;
    }

}
