package io.github.adam035.networkdrive.domain.service;

import io.github.adam035.networkdrive.domain.exception.DirectoryIsNotVolumeException;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.DirectoryRepository;
import io.github.adam035.networkdrive.domain.repository.VolumeKeyEnvelopeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DirectoryServiceTest {

    private DirectoryRepository repository;

    private VolumeKeyEnvelopeRepository envelopeRepository;

    private DirectoryService service;

    @BeforeEach
    void setUp() {
        repository = mock(DirectoryRepository.class);
        envelopeRepository = mock(VolumeKeyEnvelopeRepository.class);
        service = new DirectoryService(repository, envelopeRepository);
    }

    @ParameterizedTest
    @CsvSource({"/alice, /alice", "/alice/docs/file.txt, /alice"})
    void shouldFindVolumeForStoragePath(String path, String volumePath) {
        Directory resource = new Directory();
        resource.setPath(path);
        Directory volume = new Directory();
        when(repository.findByPath(volumePath)).thenReturn(Optional.of(volume));

        assertEquals(volume, service.getVolume(resource));
    }

    @Test
    void shouldRejectVolumeKeyLookupForChildDirectory() {
        Directory directory = new Directory();
        directory.setId("directory-1");
        directory.setParentId("volume-1");

        assertThrows(DirectoryIsNotVolumeException.class, () -> service.hasVolumeKey(directory));
    }

    @Test
    void shouldUpdateSizesOfDirectoryAndAncestors() {
        Directory parent = new Directory();
        parent.setId("volume-1");
        parent.setSize(10L);
        Directory child = new Directory();
        child.setId("directory-1");
        child.setParentId("volume-1");
        child.setSize(3L);
        when(repository.findById("volume-1")).thenReturn(Optional.of(parent));

        service.updateSize(child, 5);

        assertEquals(8L, child.getSize());
        assertEquals(15L, parent.getSize());
        verify(repository).save(child);
        verify(repository).save(parent);
    }

}
