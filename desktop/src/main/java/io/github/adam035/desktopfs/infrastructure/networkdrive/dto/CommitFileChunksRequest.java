package io.github.adam035.desktopfs.infrastructure.networkdrive.dto;

import java.util.Map;

public record CommitFileChunksRequest(
        long size,
        Long expectedRevision,
        Map<Long, String> chunkKeys
) {
}
