package com.example.commons.exceptions.auth0;

import org.springframework.http.HttpStatus;

public class Auth0UnavailableException extends Auth0IntegrationException {
    public Auth0UnavailableException(String message, Throwable cause) {
        super(HttpStatus.SERVICE_UNAVAILABLE, message, cause);
    }
}
