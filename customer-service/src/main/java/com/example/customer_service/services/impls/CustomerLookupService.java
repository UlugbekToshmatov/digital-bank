package com.example.customer_service.services.impls;

import com.example.customer_service.entities.Customer;
import com.example.customer_service.repositories.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomerLookupService {
    private final CustomerRepository customerRepository;

    // We want to guarantee that the lookup executes in a fresh transaction, independently of a
    // failed creation transaction
    @Transactional(
        readOnly = true,
        propagation = Propagation.REQUIRES_NEW
    )
    public Optional<Customer> findByExternalId(String externalId) {
        return customerRepository.findByExternalId(externalId);
    }
}
