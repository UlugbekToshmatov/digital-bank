package com.example.commons.exceptions.api;

import org.springframework.http.HttpStatus;

public class OperationNotSupportedException extends ApiException {
    public OperationNotSupportedException() {
        super(HttpStatus.BAD_REQUEST, "Operation not supported");
    }
}
