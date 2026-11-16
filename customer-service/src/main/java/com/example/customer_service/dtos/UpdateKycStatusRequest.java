package com.example.customer_service.dtos;

import com.example.customer_service.enums.KycStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateKycStatusRequest(
    @NotNull(message = "KYC status must be provided")
    KycStatus status
) {
}
