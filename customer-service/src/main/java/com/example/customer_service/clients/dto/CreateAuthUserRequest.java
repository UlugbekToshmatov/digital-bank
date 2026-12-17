package com.example.customer_service.clients.dto;

public record CreateAuthUserRequest(
    String email,
    String password,
    String customerExternalId
) {
}
