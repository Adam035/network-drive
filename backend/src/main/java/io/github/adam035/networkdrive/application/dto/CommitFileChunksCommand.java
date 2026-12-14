package io.github.adam035.networkdrive.application.dto;

import java.util.Map;

public record CommitFileChunksCommand(
        long size,
        Long expectedRevision,
        Map<Long, String> chunkKeys
) {
}
