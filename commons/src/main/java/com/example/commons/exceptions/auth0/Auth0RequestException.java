package com.example.commons.exceptions.auth0;

import org.springframework.http.HttpStatus;

public class Auth0RequestException extends Auth0IntegrationException {
    public Auth0RequestException(HttpStatus httpStatus, String message, Throwable cause) {
        super(httpStatus, message, cause);
    }
}
