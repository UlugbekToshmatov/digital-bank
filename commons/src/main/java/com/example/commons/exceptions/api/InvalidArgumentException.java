package com.example.commons.exceptions.api;

import org.springframework.http.HttpStatus;

public class InvalidArgumentException extends ApiException {
    public InvalidArgumentException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
