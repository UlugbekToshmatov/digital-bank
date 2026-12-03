package com.example.commons.exceptions.api;

import org.springframework.http.HttpStatus;

public class CustomerNotFoundException extends ApiException {
    public CustomerNotFoundException(String id) {
        super(HttpStatus.NOT_FOUND, String.format("Customer with ID=%s not found", id));
    }
}
