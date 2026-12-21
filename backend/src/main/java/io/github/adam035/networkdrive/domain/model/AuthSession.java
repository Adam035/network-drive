package io.github.adam035.networkdrive.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class AuthSession {

    private String id;

    private String userId;

    private String refreshTokenId;

    private Instant expiresAt;

    private Instant revokedAt;

}
