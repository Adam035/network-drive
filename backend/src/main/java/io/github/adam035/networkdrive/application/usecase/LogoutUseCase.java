package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.port.AuthTokenPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LogoutUseCase {

    private final AuthTokenPort authTokenPort;

    public void logout(String refreshToken) {
        authTokenPort.revokeAuthTokens(refreshToken);
    }

}
