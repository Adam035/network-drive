package io.github.adam035.desktopfs.infrastructure.networkdrive.adapter;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NetworkDrivePathAdapterTest {

    @ParameterizedTest
    @CsvSource({
            "docs/file.txt, /alice/docs/file.txt",
            "'/docs/file.txt', /alice/docs/file.txt",
            "'/alice/docs/file.txt', /alice/docs/file.txt",
            "'/alice/docs/', /alice/docs"
    })
    void shouldNormalizePathUnderVolume(String path, String expected) {
        assertEquals(expected, new NetworkDrivePathAdapter().normalizePath(path, "alice"));
    }

}
