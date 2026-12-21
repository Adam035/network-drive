package io.github.adam035.networkdrive.application.exception;

public class CannotDeleteLastCredentialException extends RuntimeException {
    public CannotDeleteLastCredentialException() {
        super("Cannot delete the last credential");
    }
}
