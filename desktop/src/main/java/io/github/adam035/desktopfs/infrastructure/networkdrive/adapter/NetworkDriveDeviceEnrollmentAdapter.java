package io.github.adam035.desktopfs.infrastructure.networkdrive.adapter;

import io.github.adam035.desktopfs.application.auth.AuthSession;
import io.github.adam035.desktopfs.application.dto.VolumeKeyRewrapTask;
import io.github.adam035.desktopfs.application.port.DeviceEnrollmentPort;
import io.github.adam035.desktopfs.infrastructure.networkdrive.dto.CompleteDeviceEnrollmentRequest;
import io.github.adam035.desktopfs.infrastructure.networkdrive.dto.VolumeKeyRewrapTaskResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Arrays;
import java.util.Base64;
import java.util.Collection;
import java.util.List;

@Component
@RequiredArgsConstructor
public class NetworkDriveDeviceEnrollmentAdapter implements DeviceEnrollmentPort {

    private final AuthSession authSession;

    private final RestClient networkDriveClient;

    @Override
    public Collection<VolumeKeyRewrapTask> getPendingDeviceEnrollments(String deviceId) {
        VolumeKeyRewrapTaskResponse[] responses = networkDriveClient.get()
                .uri("/api/device/enrollments")
                .header("Authorization", "Bearer ".concat(getAccessToken()))
                .header("X-Device-Id", deviceId)
                .retrieve()
                .body(VolumeKeyRewrapTaskResponse[].class);

        if (responses == null) {
            return List.of();
        }

        Base64.Decoder decoder = Base64.getUrlDecoder();
        return Arrays.stream(responses)
                .map(response -> new VolumeKeyRewrapTask(
                        response.requestId(),
                        decoder.decode(response.newDevicePublicKey()),
                        decoder.decode(response.encryptedVolumeKey())
                ))
                .toList();
    }

    @Override
    public void completeDeviceEnrollment(String deviceId, String requestId, byte[] encryptedVolumeKey) {
        networkDriveClient.post()
                .uri("/api/device/enroll/complete")
                .header("Authorization", "Bearer ".concat(getAccessToken()))
                .header("X-Device-Id", deviceId)
                .body(new CompleteDeviceEnrollmentRequest(requestId, encryptedVolumeKey))
                .retrieve()
                .toBodilessEntity();
    }

    private String getAccessToken() {
        return authSession.getAccessToken()
                .orElseThrow(() -> new IllegalStateException("Access token is not available"));
    }

}
