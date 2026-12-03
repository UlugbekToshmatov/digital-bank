package com.example.commons.exceptions.auth0;

import org.springframework.http.HttpStatus;

import java.time.Duration;

public class Auth0RateLimitException extends Auth0IntegrationException {
    private final Duration retryAfter;

    public Auth0RateLimitException(String message, Throwable cause, Duration retryAfter) {
        super(HttpStatus.SERVICE_UNAVAILABLE, message, cause);
        this.retryAfter = retryAfter;
    }

    public Duration getRetryAfter() {
        return retryAfter;
    }
}
