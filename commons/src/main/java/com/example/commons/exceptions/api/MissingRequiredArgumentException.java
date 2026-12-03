package com.example.commons.exceptions.api;

import org.springframework.http.HttpStatus;

public class MissingRequiredArgumentException extends ApiException {
    public MissingRequiredArgumentException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
