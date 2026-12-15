package io.github.adam035.desktopfs.infrastructure.networkdrive.adapter;

import io.github.adam035.desktopfs.application.auth.AuthSession;
import io.github.adam035.desktopfs.application.port.VolumeKeyPort;
import io.github.adam035.desktopfs.infrastructure.networkdrive.dto.VolumeKeyEnvelopeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Base64;

@Component
@RequiredArgsConstructor
public class NetworkDriveVolumeKeyAdapter implements VolumeKeyPort {

    private final AuthSession authSession;

    private final RestClient networkDriveClient;

    @Override
    @Cacheable(cacheNames = "volumeKeyEnvelopes", key = "{#volumeLabel, #deviceId, @authSession.getAccessToken().orElseThrow()}")
    public byte[] getEncryptedVolumeKey(String volumeLabel, String deviceId) {
        String authToken = authSession.getAccessToken()
                .orElseThrow(() -> new IllegalStateException("Access token is not available"));

        VolumeKeyEnvelopeResponse response = networkDriveClient.get()
                .uri("/api/volumes/".concat(volumeLabel).concat("/key-envelope"))
                .header("Authorization", "Bearer ".concat(authToken))
                .header("X-Device-Id", deviceId)
                .retrieve()
                .body(VolumeKeyEnvelopeResponse.class);

        if (response == null || response.encryptedKey() == null) {
            throw new IllegalStateException("Volume key envelope is not available");
        }

        return Base64.getUrlDecoder().decode(response.encryptedKey());
    }

}
