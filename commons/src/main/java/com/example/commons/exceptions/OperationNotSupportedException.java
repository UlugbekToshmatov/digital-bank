package com.example.commons.exceptions;

import org.springframework.http.HttpStatus;

public class OperationNotSupportedException extends ApiException {
    public OperationNotSupportedException() {
        super(HttpStatus.BAD_REQUEST, "Operation not supported");
    }
}
