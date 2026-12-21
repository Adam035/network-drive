package io.github.adam035.networkdrive.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.EqualsAndHashCode;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "auth_sessions")
@EqualsAndHashCode(callSuper = true)
public class AuthSessionEntity extends BaseEntity {

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "refresh_token_id", nullable = false)
    private String refreshTokenId;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

}
