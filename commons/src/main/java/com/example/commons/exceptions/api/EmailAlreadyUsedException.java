package com.example.commons.exceptions.api;

import org.springframework.http.HttpStatus;

public class EmailAlreadyUsedException extends ApiException {
    public EmailAlreadyUsedException(String email) {
        super(HttpStatus.CONFLICT, String.format("Email '%s' already used", email));
    }
}
