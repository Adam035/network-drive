package io.github.adam035.networkdrive.infrastructure.security.adapter;

import io.github.adam035.networkdrive.application.port.JwtPort;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthUserExtractorAdapterTest {

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @ParameterizedTest
    @CsvSource({"true", "false"})
    void shouldReturnUserOnlyWhenTokenSubjectExistsInRepository(boolean exists) {
        JwtPort jwt = mock(JwtPort.class);
        UserRepository users = mock(UserRepository.class);
        User user = new User();
        user.setId("user-1");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("user-1", "token"));
        when(jwt.extractClaim(eq("token"), any())).thenReturn("user-1");
        when(users.findById("user-1")).thenReturn(exists ? Optional.of(user) : Optional.empty());

        assertEquals(exists ? Optional.of(user) : Optional.empty(),
                new AuthUserExtractorAdapter(jwt, users).extractUser());
    }

}
