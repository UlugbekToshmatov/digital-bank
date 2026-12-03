package com.example.commons.exceptions.auth0;

import org.springframework.http.HttpStatus;

public class Auth0ResponseException extends Auth0IntegrationException {
    public Auth0ResponseException(String message) {
        super(HttpStatus.BAD_GATEWAY, message);
    }

    public Auth0ResponseException(String message, Throwable cause) {
        super(HttpStatus.BAD_GATEWAY, message, cause);
    }
}
