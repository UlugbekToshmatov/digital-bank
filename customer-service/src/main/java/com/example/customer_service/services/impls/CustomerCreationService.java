package com.example.customer_service.services.impls;

import com.example.customer_service.dtos.CustomerCreatedResponse;
import com.example.customer_service.dtos.CustomerRequest;
import com.example.customer_service.entities.Customer;
import com.example.customer_service.mappers.CustomerMapper;
import com.example.customer_service.repositories.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerCreationService {
    private final CustomerRepository customerRepository;

    // This guarantees that the customer creation operation always runs in a fresh separate transaction. When the unique
    // constraint is violated in concurrent insert operations, the second transaction rolls back and throws exception.
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public CustomerCreatedResponse create(CustomerRequest request, String requestFingerprint) {
        Customer customer = CustomerMapper.toEntity(request, requestFingerprint);
        customerRepository.saveAndFlush(customer);

        return CustomerMapper.toCreateResponse(customer);
    }
}
