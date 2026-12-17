package com.example.customer_service.services.impls;

import com.example.commons.exceptions.api.*;
import com.example.customer_service.clients.AuthClient;
import com.example.customer_service.clients.dto.CreateAuthUserRequest;
import com.example.customer_service.dtos.*;
import com.example.customer_service.entities.Customer;
import com.example.customer_service.enums.KycStatus;
import com.example.customer_service.mappers.CustomerMapper;
import com.example.customer_service.repositories.CustomerRepository;
import com.example.customer_service.services.CustomerService;
import com.example.customer_service.utils.ConstraintViolationTranslator;
import com.example.customer_service.utils.FingerprintGenerator;
import com.example.customer_service.utils.RequestTrimmer;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {
    private final CustomerRepository customerRepository;
    private final CustomerCreationService creationService;
    private final CustomerLookupService lookupService;
    private final AuthClient authClient;

    @Value("${auth0.user.password}")
    private String password;

    // Important: this orchestrator method must not have an active transaction surrounding the entire operation in
    // order to create fresh transactions for create and lookup transactions independently/separately.
    // Implementation order:
    // 1. Check whether the customer already exists by externalId.
    // 2. If it exists, compare fingerprints.
    // 3. If it doesn't exist, attempt creation.
    // 4. If the DB rejects insertion because of the external ID, read the existing customer in a new transaction.
    // 5. Compare fingerprints and return the appropriate result.
    // 6. Also, distinguish externalId from email to prevent accidentally interpreting an email violation as an
    // idempotency conflict.
    @Override
    public CustomerCreatedResponse create(CustomerRequest request) {
        // Trim request
        RequestTrimmer.trimRequest(request);

        // Replay response by externalId if already exists
        String requestFingerprint = FingerprintGenerator.hashCreateRequest(request);
        Optional<Customer> customerByExternalId = lookupService.findByExternalId(request.getExternalId());
        if (customerByExternalId.isPresent()) {
            return resolveIdempotency(customerByExternalId.get(), requestFingerprint);
        }

        // Check if email already exists - requests with different externalIDs & same email/fingerprint reaches this point
        if (customerRepository.findByEmail(request.getEmail()).isPresent())
            throw new EmailAlreadyUsedException(request.getEmail());

        try {
            return creationService.create(request, requestFingerprint);
        } catch (DataIntegrityViolationException exception) {
            // The second failed transaction from two identical concurrent requests is replayed here based on the first
            // transaction that succeeds. The failed transaction has already rolled back before lookup transaction starts.
            RuntimeException thrownException = ConstraintViolationTranslator.translate(exception, request.getEmail());
            if (thrownException instanceof IdempotencyKeyReuseException) {
                Optional<Customer> newCustomerByExternalId = lookupService.findByExternalId(request.getExternalId());
                if (newCustomerByExternalId.isPresent())
                    return resolveIdempotency(newCustomerByExternalId.get(), requestFingerprint);

                throw new InternalServerErrorException("Unexpected persistence problem");
            }

            // If two different concurrent requests but with the same email address are sent, the second failed
            // transaction's request should be informed that the email has already been used.
            // If the exception is about some other kind of DB constraint violation, it should also be thrown.
            throw thrownException;
        }
    }

    @Override
    @Transactional      // Guarantees the whole method performs in a single DB transaction
    public CustomerKycStatusUpdateResponse updateKycStatus(String externalId, KycStatus kycStatus, Integer expectedVersion) {
        // As the method is @Transactional, Hibernate keeps track of the 'customer' entity in the persistence
        // context to do dirty checking on DB flush
        Customer customer = customerRepository.findByExternalId(externalId)
            .orElseThrow(() -> new CustomerNotFoundException(externalId));

        if (!expectedVersion.equals(customer.getVersion()))
            throw new VersionMismatchException(customer.getVersion(), expectedVersion);

        if (customer.getKycStatus() == kycStatus)
            return CustomerMapper.toStatusUpdateResponse(customer);

        switch (kycStatus) {
            case VERIFIED -> {
                customer.setKycStatus(kycStatus);
                customer.setActive(Boolean.TRUE);
            }
            case REJECTED -> {
                customer.setKycStatus(kycStatus);
                customer.setActive(Boolean.FALSE);
            }
            case PENDING -> throw new OperationNotSupportedException();
        }

        try {
            customerRepository.flush();
        } catch (OptimisticLockingFailureException e) {
            throw new ConcurrentUpdateException();
        }

        if (customer.getKycStatus() == KycStatus.VERIFIED) {
            // Todo: Create login credentials for this customer using Outbox pattern.
            // Do not call an external API from within a transaction.
            authClient.createUser(new CreateAuthUserRequest(customer.getEmail(), password, externalId));
        }

        return CustomerMapper.toStatusUpdateResponse(customer);
    }

    @Override
    @Transactional
    public CustomerResponse updateByExternalId(String externalId, CustomerUpdateRequest request, Integer expectedVersion) {
        Customer customer = customerRepository.findByExternalId(externalId)
            .orElseThrow(() -> new CustomerNotFoundException(externalId));

        if (!customer.getVersion().equals(expectedVersion))
            throw new VersionMismatchException(customer.getVersion(), expectedVersion);

        RequestTrimmer.trimRequest(request);

        // Only if the left part evaluates to true, query to DB is sent to check if email is used
        if (!request.getEmail().equals(customer.getEmail()) && customerRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyUsedException(request.getEmail());
        }

        CustomerMapper.fromUpdateRequest(request, customer);

        try {
            customerRepository.flush();
        } catch (OptimisticLockingFailureException e) {
            // The second of two concurrent requests might reach up to this point getting optimistic locking exception
            throw new ConcurrentUpdateException();
        } catch (DataIntegrityViolationException e) {
            // The second transaction of two concurrent requests with the same email address might also get unique
            // constraint violation for the email column. If the transaction violates any other kind of constraint
            // checks, that violation exception should also be thrown anyway.
            throw ConstraintViolationTranslator.translate(e, request.getEmail());
        }

        // Todo: Send email update request to Auth0 also using Outbox pattern if email changes

        return CustomerMapper.toResponse(customer);
    }

    @Override
    public CustomerResponse getByExternalId(String externalId) {
        Customer customer = customerRepository.findByExternalId(externalId)
            .orElseThrow(() -> new CustomerNotFoundException(externalId));

        return CustomerMapper.toResponse(customer);
    }

    @Override
    public Boolean existsByExternalId(String externalId) {
        return customerRepository.existsByExternalId(externalId);
    }

    @Override
    public Boolean existsByEmail(String email) {
        return customerRepository.existsByEmail(email);
    }

    private CustomerCreatedResponse resolveIdempotency(Customer existing, String requestFingerprint) {
        if (existing.getRequestFingerprint().equals(requestFingerprint))
            return CustomerMapper.toCreateResponse(existing);

        throw new IdempotencyKeyReuseException();
    }
}
