package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.AuthTokensResult;
import io.github.adam035.networkdrive.application.port.AuthTokenPort;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@AllArgsConstructor
public class RotateTokensUseCase {

    private final AuthTokenPort authTokenPort;

    public AuthTokensResult rotateAuthTokens(String refreshToken) {
        AuthTokensResult tokens = authTokenPort.rotateAuthTokens(refreshToken);
        log.info("Rotated authentication tokens");
        return tokens;
    }

}
