package io.github.adam035.networkdrive.application.exception;

public class CredentialNotFoundException extends RuntimeException {
    public CredentialNotFoundException(String credentialId) {
        super("Credential " + credentialId + " not found for the current user");
    }
}
