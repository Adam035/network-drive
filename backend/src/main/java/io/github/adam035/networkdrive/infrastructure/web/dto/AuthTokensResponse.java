package io.github.adam035.networkdrive.infrastructure.web.dto;

public record AuthTokensResponse(
        String accessToken,
        String refreshToken
) {
}
