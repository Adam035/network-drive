package io.github.adam035.desktopfs.domain.service;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertFalse;

class VolumeServiceTest {

    @Test
    void shouldChooseUnusedDriveLetter() {
        String path = new VolumeService().chooseVolumePath().toString();

        assertFalse(Arrays.stream(File.listRoots())
                .map(File::getPath)
                .anyMatch(path::equalsIgnoreCase));
    }

}
