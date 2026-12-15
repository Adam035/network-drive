package io.github.adam035.networkdrive.infrastructure.web.dto;

public record UserCreationRequest(
        String username,
        String email
) {
}
