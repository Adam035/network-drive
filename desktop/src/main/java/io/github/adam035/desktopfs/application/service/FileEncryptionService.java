package io.github.adam035.desktopfs.application.service;

import io.github.adam035.desktopfs.application.port.EncryptionPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.ByteBuffer;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileEncryptionService {

    public static final int CHUNK_SIZE = 1024 * 1024;

    private static final int NONCE_LENGTH = 12;

    private static final int TAG_LENGTH = 16;

    private final EncryptionPort encryptionPort;

    private final VolumeKeyService volumeKeyService;

    private final SecureRandom secureRandom;

    public byte[] encryptChunk(byte[] plaintext, String fileId, long index, String volumeLabel) {
        byte[] nonce = new byte[NONCE_LENGTH];
        secureRandom.nextBytes(nonce);
        byte[] volumeKey = volumeKeyService.getVolumeKey(volumeLabel);

        try {
            byte[] ciphertext = encryptionPort.encrypt(plaintext, volumeKey, nonce, associatedData(fileId, index));
            return ByteBuffer.allocate(NONCE_LENGTH + ciphertext.length)
                    .put(nonce)
                    .put(ciphertext)
                    .array();
        } finally {
            Arrays.fill(volumeKey, (byte) 0);
        }
    }

    public byte[] decryptChunk(byte[] payload, String fileId, long index, int expectedLength, String volumeLabel) {
        if (payload == null || payload.length != expectedLength + NONCE_LENGTH + TAG_LENGTH) {
            throw new IllegalStateException("Invalid encrypted file chunk");
        }

        byte[] nonce = Arrays.copyOfRange(payload, 0, NONCE_LENGTH);
        byte[] ciphertext = Arrays.copyOfRange(payload, NONCE_LENGTH, payload.length);
        byte[] volumeKey = volumeKeyService.getVolumeKey(volumeLabel);

        try {
            byte[] plaintext = encryptionPort.decrypt(ciphertext, volumeKey, nonce, associatedData(fileId, index));

            if (plaintext.length != expectedLength) {
                throw new IllegalStateException("Invalid decrypted file chunk length");
            }

            return plaintext;
        } finally {
            Arrays.fill(volumeKey, (byte) 0);
        }
    }

    private byte[] associatedData(String fileId, long index) {
        UUID id = UUID.fromString(fileId);
        return ByteBuffer.allocate(24)
                .putLong(id.getMostSignificantBits())
                .putLong(id.getLeastSignificantBits())
                .putLong(index)
                .array();
    }

}
