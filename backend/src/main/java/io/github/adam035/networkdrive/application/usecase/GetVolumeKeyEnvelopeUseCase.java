package io.github.adam035.networkdrive.application.usecase;

import io.github.adam035.networkdrive.application.dto.VolumeKeyEnvelopeResult;
import io.github.adam035.networkdrive.application.exception.UnauthorizedException;
import io.github.adam035.networkdrive.application.port.AuthUserExtractorPort;
import io.github.adam035.networkdrive.domain.exception.StorageResourceNotFoundException;
import io.github.adam035.networkdrive.domain.exception.UserDoesNotExist;
import io.github.adam035.networkdrive.domain.model.Device;
import io.github.adam035.networkdrive.domain.model.Directory;
import io.github.adam035.networkdrive.domain.model.User;
import io.github.adam035.networkdrive.domain.repository.DeviceRepository;
import io.github.adam035.networkdrive.domain.repository.DirectoryRepository;
import io.github.adam035.networkdrive.domain.service.AccessService;
import io.github.adam035.networkdrive.domain.service.VolumeKeyEnvelopeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Base64;

@Component
@RequiredArgsConstructor
@Slf4j
public class GetVolumeKeyEnvelopeUseCase {

    private final AuthUserExtractorPort authUserExtractorPort;

    private final DirectoryRepository directoryRepository;

    private final DeviceRepository deviceRepository;

    private final AccessService accessService;

    private final VolumeKeyEnvelopeService volumeKeyEnvelopeService;

    public VolumeKeyEnvelopeResult getVolumeKeyEnvelope(String volumeLabel, String deviceId) {
        User user = authUserExtractorPort.extractUser()
                .orElseThrow(UserDoesNotExist::new);

        String path = "/".concat(volumeLabel);
        Directory volume = directoryRepository.findByPath(path)
                .orElseThrow(() -> new StorageResourceNotFoundException(path));

        if (!accessService.canAccess(volume, user)) {
            throw new UnauthorizedException();
        }

        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(UnauthorizedException::new);

        if (!device.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException();
        }

        VolumeKeyEnvelopeResult result = volumeKeyEnvelopeService.findActiveForDevice(volume, device)
                .map(envelope -> new VolumeKeyEnvelopeResult(
                        Base64.getUrlEncoder().encodeToString(envelope.getEncryptedKey())
                ))
                .orElseThrow(() -> new IllegalStateException("No active volume key envelope for device"));
        log.info("Provided volume key envelope for device {} and volume {}", deviceId, volume.getId());
        return result;
    }

}
