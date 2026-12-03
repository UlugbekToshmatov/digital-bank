package com.example.commons.exceptions.auth0;

import org.springframework.http.HttpStatus;

public class Auth0AccessTokenAcquisitionException extends Auth0IntegrationException {
    public Auth0AccessTokenAcquisitionException() {
        super(HttpStatus.BAD_GATEWAY, "Failed to get access token from Auth0 Management API");
    }
}
