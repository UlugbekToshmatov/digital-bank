package com.example.customer_service.utils;

import com.example.commons.exceptions.api.EmailAlreadyUsedException;
import com.example.commons.exceptions.api.IdempotencyKeyReuseException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

public final class ConstraintViolationTranslator {
    private ConstraintViolationTranslator() {}

    public static RuntimeException translate(DataIntegrityViolationException ex, String email) {
        String constraintName = ConstraintViolationTranslator
            .getConstraintName(ex)
            .orElse("");

        return switch (constraintName) {
            case "uq_customers_email" ->
                new EmailAlreadyUsedException(email);

            case "uq_customers_external_id" ->
                new IdempotencyKeyReuseException();

            default -> ex;
        };
    }

    private static Optional<String> getConstraintName(Throwable throwable) {
        Throwable current = throwable;

        while (current != null) {
            if (current instanceof ConstraintViolationException ex)
                return Optional.ofNullable(ex.getConstraintName());

            current = current.getCause();
        }

        return Optional.empty();
    }

}
