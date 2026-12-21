package io.github.adam035.networkdrive.application.dto;

public record AccessibleVolumeResult(
        String volumeLabel,
        String ownerUsername,
        boolean owner
) {
}
