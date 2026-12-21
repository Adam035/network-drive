package io.github.adam035.desktopfs.application.exception;

public class InvalidRefreshTokenException extends RuntimeException {
    public InvalidRefreshTokenException(Throwable cause) {
        super("Refresh token is no longer valid", cause);
    }
}
