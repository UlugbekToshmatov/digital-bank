package com.example.commons.exceptions.api;

import org.springframework.http.HttpStatus;

public class ConnectionTimeoutException extends ApiException {
    public ConnectionTimeoutException(String message) {
        super(HttpStatus.REQUEST_TIMEOUT, message);
    }
}
