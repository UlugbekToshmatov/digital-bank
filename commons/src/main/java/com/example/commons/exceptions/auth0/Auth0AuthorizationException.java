package com.example.commons.exceptions.auth0;

import org.springframework.http.HttpStatus;

public class Auth0AuthorizationException extends Auth0IntegrationException {
    public Auth0AuthorizationException(String message, Throwable cause) {
        super(HttpStatus.BAD_GATEWAY, message, cause);
    }
}
