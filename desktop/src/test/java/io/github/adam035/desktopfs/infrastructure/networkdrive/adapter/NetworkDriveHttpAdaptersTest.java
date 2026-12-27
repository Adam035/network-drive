package io.github.adam035.desktopfs.infrastructure.networkdrive.adapter;

import io.github.adam035.desktopfs.application.auth.AuthSession;
import io.github.adam035.desktopfs.application.dto.KeyPair;
import io.github.adam035.desktopfs.application.port.KeyGeneratorPort;
import io.github.adam035.desktopfs.application.port.SecureStorePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.Optional;
import java.security.SecureRandom;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class NetworkDriveHttpAdaptersTest {

    private AuthSession session;

    private RestClient client;

    private MockRestServiceServer server;

    @BeforeEach
    void setUp() {
        session = mock(AuthSession.class);
        when(session.getAccessToken()).thenReturn(Optional.of("access"));
        RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost");
        server = MockRestServiceServer.bindTo(builder).build();
        client = builder.build();
    }

    @Test
    void shouldDecodeVolumeKeyEnvelopeFromAuthenticatedResponse() {
        server.expect(once(), requestTo("http://localhost/api/volumes/alice/key-envelope"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer access"))
                .andExpect(header("X-Device-Id", "device-1"))
                .andRespond(withSuccess("{\"encryptedKey\":\"AQI=\"}", MediaType.APPLICATION_JSON));

        assertArrayEquals(new byte[]{1, 2},
                new NetworkDriveVolumeKeyAdapter(session, client).getEncryptedVolumeKey("alice", "device-1"));

        server.verify();
    }

    @Test
    void shouldReadAvailableVolumeLabelsFromAuthenticatedResponse() {
        server.expect(once(), requestTo("http://localhost/api/volumes"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer access"))
                .andRespond(withSuccess("[\"alice\",\"shared\"]", MediaType.APPLICATION_JSON));

        assertEquals(java.util.Set.of("alice", "shared"),
                new NetworkDriveVolumeAdapter(session, client).getAvailableVolumeLabels());

        server.verify();
    }

    @Test
    void shouldUploadEncryptedFileChunkAsBinaryAndReadStorageKey() {
        server.expect(once(), requestTo("http://localhost/files/file-1/chunks/0"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer access"))
                .andExpect(content().contentType(MediaType.APPLICATION_OCTET_STREAM))
                .andRespond(withSuccess("{\"storageKey\":\"chunk-1\"}", MediaType.APPLICATION_JSON));

        assertEquals("chunk-1", new NetworkDriveFileAdapter(session, client)
                .uploadChunk("file-1", 0, new byte[]{1, 2}));

        server.verify();
    }

    @Test
    void shouldCreateDirectoryWithAuthenticatedRequest() {
        server.expect(once(), requestTo("http://localhost/directories"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer access"))
                .andRespond(withSuccess("{\"id\":\"directory-1\"}", MediaType.APPLICATION_JSON));

        assertEquals("directory-1", new NetworkDriveDirectoryAdapter(session, client)
                .createDirectory("/alice/docs").getId());

        server.verify();
    }

    @Test
    void shouldReturnEmptyWhenStorageResourceIsMissing() {
        server.expect(once(), requestTo("http://localhost/storage-resources/alice/missing"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertTrue(new NetworkDriveStorageResourceAdapter(session, client)
                .getStorageResource("/alice/missing").isEmpty());

        server.verify();
    }

    @Test
    void shouldSetSessionTokensAfterRefreshResponse() {
        server.expect(once(), requestTo("http://localhost/api/auth/token/rotate"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Cookie", "refreshToken=old-refresh"))
                .andRespond(withSuccess("{\"accessToken\":\"new-access\",\"refreshToken\":\"new-refresh\"}",
                        MediaType.APPLICATION_JSON));

        new NetworkDriveAuthTokenAdapter(session, client).rotateAuthTokens("old-refresh");

        org.mockito.Mockito.verify(session).setAccessToken("new-access");
        org.mockito.Mockito.verify(session).setRefreshToken("new-refresh");
        server.verify();
    }

    @Test
    void shouldDecodePendingDeviceEnrollmentTask() {
        server.expect(once(), requestTo("http://localhost/api/device/enrollments"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("X-Device-Id", "device-1"))
                .andRespond(withSuccess("[{\"requestId\":\"request-1\",\"newDevicePublicKey\":\"AQI=\",\"encryptedVolumeKey\":\"AwQ=\"}]",
                        MediaType.APPLICATION_JSON));

        var tasks = new NetworkDriveDeviceEnrollmentAdapter(session, client)
                .getPendingDeviceEnrollments("device-1");

        assertEquals(1, tasks.size());
        assertArrayEquals(new byte[]{1, 2}, tasks.iterator().next().newDevicePublicKey());
        assertArrayEquals(new byte[]{3, 4}, tasks.iterator().next().encryptedVolumeKey());
        server.verify();
    }

    @Test
    void shouldStoreDeviceIdAndPrivateKeyAfterRegistration() {
        SecureStorePort store = mock(SecureStorePort.class);
        KeyGeneratorPort keys = mock(KeyGeneratorPort.class);
        byte[] privateKey = {1, 2};
        when(keys.generateKeyPair()).thenReturn(new KeyPair(privateKey, new byte[]{3, 4}));
        server.expect(once(), requestTo("http://localhost/api/device/enroll/initialize"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer access"))
                .andRespond(withSuccess("{\"deviceId\":\"device-1\",\"status\":\"COMPLETED\"}",
                        MediaType.APPLICATION_JSON));

        new NetworkDriveDeviceRegistrationAdapter(session, client, new SecureRandom(), store, keys)
                .registerDevice();

        org.mockito.Mockito.verify(store).put("device-private-key", privateKey);
        org.mockito.Mockito.verify(store).put("device-id", "device-1".getBytes());
        server.verify();
    }

}
