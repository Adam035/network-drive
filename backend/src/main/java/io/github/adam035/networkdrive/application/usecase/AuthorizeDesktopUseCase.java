package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.OAuth2Attempt;
import io.github.adam035.networkdrive.application.dto.OAuth2Command;
import io.github.adam035.networkdrive.application.dto.OAuth2Result;
import io.github.adam035.networkdrive.application.exception.AuthorizationException;
import io.github.adam035.networkdrive.application.mapper.OAuth2AttemptMapper;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.application.port.AuthorizationCodeStorePort;
import io.github.adam035.networkdrive.domain.exception.UserDoesNotExist;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;

import static io.github.adam035.networkdrive.application.enumerate.ResponseType.CODE;
import static io.github.adam035.networkdrive.application.enumerate.CodeChallengeMethod.S256;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuthorizeDesktopUseCase {

    private final SecureRandom secureRandom;

    private final AuthUserExtractorPort authUserExtractorPort;

    private final OAuth2AttemptMapper oAuth2AttemptMapper;

    private final AuthorizationCodeStorePort authorizationCodeStorePort;

    public OAuth2Result authorizeDesktop(OAuth2Command oAuth2Command) {
        checkParameters(oAuth2Command);

        String code = generateCode();
        authUserExtractorPort.extractUser()
                .ifPresentOrElse(
                        user -> {
                            OAuth2Attempt oAuth2Attempt = oAuth2AttemptMapper.mapToOAuth2Attempt(oAuth2Command, user.getId());
                            authorizationCodeStorePort.put(code, oAuth2Attempt);
                            log.info("Authorized desktop login attempt for user {}", user.getId());
                        },
                        UserDoesNotExist::new
                );

        return new OAuth2Result(code);
    }

    private void checkParameters(OAuth2Command oAuth2Command) {
        if (!oAuth2Command.clientId().equals("desktop")) {
            throw new AuthorizationException("Unsupported client ID: ".concat(oAuth2Command.clientId()));
        }

        if (!oAuth2Command.responseType().equals(CODE)) {
            throw new AuthorizationException("Unsupported response type: ".concat(oAuth2Command.clientId()));
        }

        if (!oAuth2Command.codeChallengeMethod().equals(S256)) {
            throw new AuthorizationException("Unsupported code challenge method: ".concat(oAuth2Command.clientId()));
        }
    }

    private String generateCode() {
        byte[] codeBytes = new byte[32];
        secureRandom.nextBytes(codeBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(codeBytes);
    }

}
