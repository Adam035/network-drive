package io.github.adam035.networkdrive.domain.model;

import lombok.Data;

import java.time.Instant;

@Data
public class Credential {

    private String id;

    private byte[] authenticatorId;

    private byte[] publicKey;

    private Long signatureCount;

    private Boolean isDiscoverable;

    private String userId;

    private Instant createdAt;

}
