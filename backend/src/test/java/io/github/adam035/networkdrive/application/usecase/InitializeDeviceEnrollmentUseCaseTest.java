package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.InitializeDeviceEnrollmentCommand;
import io.github.adam035.networkdrive.application.dto.KeyPair;
import io.github.adam035.networkdrive.application.port.AsymmetricEncryptionPort;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.application.port.KeyGeneratorPort;
import io.github.adam035.networkdrive.application.port.SymmetricEncryptionPort;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.Device;
import io.github.adam035.networkdrive.domain.model.RecoveryKey;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.service.AccessService;
import io.github.adam035.networkdrive.domain.service.DeviceService;
import io.github.adam035.networkdrive.domain.service.DirectoryService;
import io.github.adam035.networkdrive.domain.service.RecoveryKeyService;
import io.github.adam035.networkdrive.domain.service.VolumeKeyEnvelopeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.security.SecureRandom;
import java.util.List;
import java.util.Optional;

import static io.github.adam035.networkdrive.application.dto.DeviceEnrollmentResult.Status.COMPLETED;
import static io.github.adam035.networkdrive.application.dto.DeviceEnrollmentResult.Status.PENDING;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class InitializeDeviceEnrollmentUseCaseTest {

    private AuthUserExtractorPort extractor;

    private AsymmetricEncryptionPort asymmetric;

    private SymmetricEncryptionPort symmetric;

    private KeyGeneratorPort keys;

    private DirectoryService directories;

    private AccessService access;

    private DeviceService devices;

    private RecoveryKeyService recoveryKeys;

    private VolumeKeyEnvelopeService envelopes;

    private User user;

    private Directory volume;

    private Device device;

    private InitializeDeviceEnrollmentUseCase useCase;

    @BeforeEach
    void setUp() {
        extractor = mock(AuthUserExtractorPort.class);
        asymmetric = mock(AsymmetricEncryptionPort.class);
        symmetric = mock(SymmetricEncryptionPort.class);
        keys = mock(KeyGeneratorPort.class);
        directories = mock(DirectoryService.class);
        access = mock(AccessService.class);
        devices = mock(DeviceService.class);
        recoveryKeys = mock(RecoveryKeyService.class);
        envelopes = mock(VolumeKeyEnvelopeService.class);
        user = new User();
        user.setId("user-1");
        volume = new Directory();
        volume.setId("volume-1");
        device = new Device();
        device.setId("device-1");
        device.setPublicKey(new byte[]{1});
        when(extractor.extractUser()).thenReturn(Optional.of(user));
        when(directories.getVolume(user)).thenReturn(volume);
        when(devices.registerDevice(user, device.getPublicKey())).thenReturn(device);
        when(access.getAllAccesses(user)).thenReturn(List.of());
        useCase = new InitializeDeviceEnrollmentUseCase(extractor, asymmetric, symmetric,
                keys, new SecureRandom(), directories, access, devices, recoveryKeys, envelopes);
    }

    @Test
    void shouldRequestEnrollmentWhenVolumeKeyAlreadyExists() {
        when(directories.hasVolumeKey(volume)).thenReturn(true);

        var result = useCase.initializeDeviceEnrollment(new InitializeDeviceEnrollmentCommand(device.getPublicKey()));

        assertEquals(PENDING, result.status());
        assertNull(result.recoveryCode());
        verify(devices).requestEnrollmentIfNeeded(device, volume);
        verify(recoveryKeys, never()).createRecoveryKey(any(), any(), any(), any());
    }

    @Test
    void shouldCreateRecoveryAndDeviceEnvelopesForFirstDevice() {
        KeyPair pair = new KeyPair(new byte[]{2}, new byte[]{3});
        RecoveryKey recoveryKey = new RecoveryKey();
        when(keys.generateKeyPair()).thenReturn(pair);
        when(recoveryKeys.createRecoveryKey(any(), any(), any(), any())).thenReturn(recoveryKey);
        when(asymmetric.encrypt(any(), any())).thenReturn(new byte[]{4});

        var result = useCase.initializeDeviceEnrollment(new InitializeDeviceEnrollmentCommand(device.getPublicKey()));

        assertEquals(COMPLETED, result.status());
        assertNotNull(result.recoveryCode());
        verify(envelopes).createVolumeKeyEnvelope(org.mockito.ArgumentMatchers.eq(volume),
                any(), org.mockito.ArgumentMatchers.isNull(), org.mockito.ArgumentMatchers.eq(recoveryKey));
        verify(envelopes).createVolumeKeyEnvelope(org.mockito.ArgumentMatchers.eq(volume),
                any(), org.mockito.ArgumentMatchers.eq(device), org.mockito.ArgumentMatchers.isNull());
    }

}
