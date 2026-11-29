package io.github.adam035.networkdrive.infrastructure.web.dto;

public record UpdateUserRequest(
        String username,
        String email,
        String accountTierName
) {
}
