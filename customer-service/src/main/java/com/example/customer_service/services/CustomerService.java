package com.example.customer_service.services;

import com.example.customer_service.dtos.*;
import com.example.customer_service.enums.KycStatus;

public interface CustomerService {
    CustomerCreatedResponse create(CustomerRequest request);
    CustomerKycStatusUpdateResponse updateKycStatus(String externalId, KycStatus status, Integer expectedVersion);
    CustomerResponse updateByExternalId(String externalId, CustomerUpdateRequest request, Integer expectedVersion);
    CustomerResponse getByExternalId(String externalId);
    Boolean existsByExternalId(String externalId);
    Boolean existsByEmail(String email);
}
