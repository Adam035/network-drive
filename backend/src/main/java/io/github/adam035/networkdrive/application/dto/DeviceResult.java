package io.github.adam035.networkdrive.application.dto;

import java.time.Instant;

public record DeviceResult(
        String id,
        Instant createdAt
) {
}
