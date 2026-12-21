package io.github.adam035.networkdrive.application.port;

import java.time.Instant;

public interface AuthSessionRevocationCachePort {

    void markRevoked(String sessionId, Instant expiresAt);

    boolean isRevoked(String sessionId);

}
