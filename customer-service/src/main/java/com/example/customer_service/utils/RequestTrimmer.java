package com.example.customer_service.utils;

import com.example.customer_service.dtos.CustomerRequest;
import com.example.customer_service.dtos.CustomerUpdateRequest;

public final class RequestTrimmer {
    private RequestTrimmer() {}

    public static void trimRequest(CustomerRequest request) {
        request.setFirstName(request.getFirstName().trim());
        request.setLastName(request.getLastName().trim());
        request.setEmail(request.getEmail().trim().toLowerCase());
        request.setPhone(request.getPhone().trim());
        request.setAddress(request.getAddress().trim());
    }

    public static void trimRequest(CustomerUpdateRequest request) {
        request.setFirstName(request.getFirstName().trim());
        request.setLastName(request.getLastName().trim());
        request.setEmail(request.getEmail().trim().toLowerCase());
        request.setPhone(request.getPhone().trim());
    }
}
