package com.example.commons.exceptions.api;

import org.springframework.http.HttpStatus;

public class ConcurrentUpdateException extends ApiException {
    public ConcurrentUpdateException() {
        super(HttpStatus.CONFLICT, "Concurrent modification occurred. Please, fetch latest version and try again.");
    }
}
