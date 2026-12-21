package io.github.adam035.networkdrive.domain.exception;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(String userId) {
        super("User " + userId + " does not exist");
    }

}
