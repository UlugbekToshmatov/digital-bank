package com.example.commons.exceptions.auth0;

import org.springframework.http.HttpStatus;

public class Auth0AuthenticationException extends Auth0IntegrationException {
    public Auth0AuthenticationException(String message, Throwable cause) {
        super(HttpStatus.BAD_GATEWAY, message, cause);
    }
}
