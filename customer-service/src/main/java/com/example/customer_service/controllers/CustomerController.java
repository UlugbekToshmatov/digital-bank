package com.example.customer_service.controllers;

import com.example.customer_service.dtos.*;
import com.example.customer_service.services.CustomerService;
import com.example.customer_service.utils.ETagUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {
    private final CustomerService customerService;


    @PostMapping("")
    public ResponseEntity<CustomerCreatedResponse> createCustomer(@Valid @RequestBody CustomerRequest request) {
        CustomerCreatedResponse response = customerService.create(request);
        URI uri = URI.create(String.format("/api/v1/customers/%s", response.getExternalId()));

        return ResponseEntity.created(uri).body(response);
    }

    @PatchMapping("/{externalId}/kyc-status")
    @PreAuthorize("hasAuthority('SCOPE_admin:users.write')")
    public ResponseEntity<CustomerKycStatusUpdateResponse> updateKycStatus(
        @PathVariable String externalId,
        @Valid @RequestBody UpdateKycStatusRequest request,
        @RequestHeader(HttpHeaders.IF_MATCH) String ifMatch
    ) {
        Integer expectedVersion = ETagUtils.extractVersion(ifMatch);
        CustomerKycStatusUpdateResponse response = customerService.updateKycStatus(
            externalId, request.status(), expectedVersion
        );
        String newVersion = ETagUtils.fromVersion(response.getVersion());

        return ResponseEntity.ok()
            .eTag(newVersion)
            .body(response);
    }

    @PatchMapping("/{externalId}")
    @PreAuthorize("hasAuthority('SCOPE_fdx:accounts.write')")
    public ResponseEntity<CustomerResponse> updateByExternalId(
        @PathVariable String externalId,
        @Valid @RequestBody CustomerUpdateRequest request,
        @RequestHeader(HttpHeaders.IF_MATCH) String ifMatch
    ) {
        Integer expectedVersion = ETagUtils.extractVersion(ifMatch);
        CustomerResponse response = customerService.updateByExternalId(externalId, request, expectedVersion);
        String newVersion = ETagUtils.fromVersion(response.getVersion());

        return ResponseEntity.ok()
            .eTag(newVersion)
            .body(response);
    }

    @GetMapping("/{externalId}")
    @PreAuthorize("hasAuthority('SCOPE_fdx:accounts.read')")
    public ResponseEntity<CustomerResponse> getByExternalId(@PathVariable String externalId) {
        CustomerResponse response = customerService.getByExternalId(externalId);
        String version = ETagUtils.fromVersion(response.getVersion());

        return ResponseEntity.ok()
            .eTag(version)
            .body(response);
    }

    @GetMapping("/{externalId}/exists")
    @PreAuthorize("hasAuthority('SCOPE_fdx:accounts.write')")
    public ResponseEntity<Boolean> existsByExternalId(@PathVariable String externalId) {
        return ResponseEntity.ok(customerService.existsByExternalId(externalId));
    }

    @GetMapping("/exists")
    @PreAuthorize("hasAuthority('SCOPE_fdx:accounts.write')")
    public ResponseEntity<Boolean> existsByEmail(@RequestParam String email) {
        return ResponseEntity.ok(customerService.existsByEmail(email));
    }
}
