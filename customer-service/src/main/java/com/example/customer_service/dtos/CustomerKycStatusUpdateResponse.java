package com.example.customer_service.dtos;

import com.example.customer_service.enums.KycStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CustomerKycStatusUpdateResponse {
    private String externalId;
    private KycStatus kycStatus;
    private Boolean active;
    private Integer version;
    private LocalDateTime updatedAt;
}
