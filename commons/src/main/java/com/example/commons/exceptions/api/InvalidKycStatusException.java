package com.example.commons.exceptions.api;

import org.springframework.http.HttpStatus;

public class InvalidKycStatusException extends ApiException {
    public InvalidKycStatusException(String status) {
        super(HttpStatus.BAD_REQUEST, String.format("Invalid KYC status provided: %s", status));
    }
}
