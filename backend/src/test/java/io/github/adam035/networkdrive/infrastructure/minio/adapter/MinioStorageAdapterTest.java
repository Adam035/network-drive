package io.github.adam035.networkdrive.infrastructure.minio.adapter;

import io.minio.GetObjectArgs;
import io.minio.GetObjectResponse;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.StatObjectResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayInputStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MinioStorageAdapterTest {

    private MinioClient client;

    private MinioStorageAdapter adapter;

    @BeforeEach
    void setUp() {
        client = mock(MinioClient.class);
        adapter = new MinioStorageAdapter(client, "bucket-1");
    }

    @Test
    void shouldUploadEncryptedChunkWithStorageKey() throws Exception {
        adapter.uploadChunk("file-1/chunk-1", new byte[]{1, 2});

        ArgumentCaptor<PutObjectArgs> captor = ArgumentCaptor.forClass(PutObjectArgs.class);
        verify(client).putObject(captor.capture());
        assertEquals("bucket-1", captor.getValue().bucket());
        assertEquals("file-1/chunk-1", captor.getValue().object());
    }

    @Test
    void shouldDownloadEncryptedChunk() throws Exception {
        GetObjectResponse response = mock(GetObjectResponse.class);
        when(response.readAllBytes()).thenReturn(new byte[]{1, 2});
        when(client.getObject(any(GetObjectArgs.class))).thenReturn(response);

        assertArrayEquals(new byte[]{1, 2}, adapter.downloadChunk("file-1/chunk-1"));
    }

    @Test
    void shouldReportMissingChunkWhenMinioFails() throws Exception {
        when(client.statObject(any(StatObjectArgs.class))).thenThrow(new RuntimeException("unavailable"));

        assertThrows(IllegalStateException.class, () -> adapter.getChunkSize("file-1/chunk-1"));
    }

}
