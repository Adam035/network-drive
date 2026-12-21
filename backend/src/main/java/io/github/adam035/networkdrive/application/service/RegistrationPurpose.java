package io.github.adam035.networkdrive.application.service;

import lombok.Getter;

@Getter
public enum RegistrationPurpose {

    ACCOUNT_REGISTRATION("account-registration"),
    ADD_CREDENTIAL("add-credential");

    private final String value;

    RegistrationPurpose(String value) {
        this.value = value;
    }

}
