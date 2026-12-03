package com.example.commons.exceptions.api;

import org.springframework.http.HttpStatus;

public class IdempotencyKeyReuseException extends ApiException {
    public IdempotencyKeyReuseException() {
        super(HttpStatus.CONFLICT, "Idempotency key already used with a different request");
    }
}
