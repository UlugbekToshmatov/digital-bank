package com.example.commons.exceptions.auth0;

import org.springframework.http.HttpStatus;

public class Auth0IntegrationException extends RuntimeException {
    private final HttpStatus httpStatus;

    public Auth0IntegrationException(String message) {
        super(message);
        this.httpStatus = HttpStatus.BAD_GATEWAY;
    }

    public Auth0IntegrationException(String message, Throwable cause) {
        super(message, cause);
        this.httpStatus = HttpStatus.BAD_GATEWAY;
    }

    public Auth0IntegrationException(HttpStatus httpStatus, String message) {
        super(message);
        this.httpStatus = httpStatus;
    }

    public Auth0IntegrationException(HttpStatus httpStatus, String message, Throwable cause) {
        super(message, cause);
        this.httpStatus = httpStatus;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}
