package com.example.commons.exceptions;

import com.example.commons.dtos.ErrorResponse;
import com.example.commons.exceptions.api.ApiException;
import com.example.commons.exceptions.auth0.Auth0IntegrationException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApiException(ApiException exception, HttpServletRequest request) {
        log.error("{}: {}", exception.getClass().getName(), exception.getMessage());

        return buildResponse(
            exception.getHttpStatus(),
            exception.getMessage(),
            request.getRequestURI()
        );
    }

    @ExceptionHandler(Auth0IntegrationException.class)
    public ResponseEntity<ErrorResponse> handleAuth0IntegrationException(Auth0IntegrationException exception, HttpServletRequest request) {
        log.error("{}: {}. Cause: {}", exception.getClass().getSimpleName(), exception.getMessage(), exception.getCause().getMessage());

        return buildResponse(
            exception.getHttpStatus(),
            exception.getHttpStatus().value() >= 500 ? exception.getMessage() : exception.getCause().getMessage(),
            request.getRequestURI()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(
        MethodArgumentNotValidException exception,
        HttpServletRequest request
    ) {
        String message = exception.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(error ->
                error.getField() + ": " +
                    error.getDefaultMessage()
            )
            .collect(Collectors.joining(", "));

        log.error("{}: {}", exception.getClass().getCanonicalName(), message);

        return buildResponse(
            HttpStatus.BAD_REQUEST,
            message,
            request.getRequestURI()
        );
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public Map<String, String> handleHandlerMethodValidationException(HandlerMethodValidationException exception) {
        log.error("{}: {}", exception.getClass().getCanonicalName(), exception.getMessage());

        Map<String, String> validationErrors = new HashMap<>();
        exception.getParameterValidationResults().forEach(
            fieldError -> validationErrors.put(Objects.requireNonNull(fieldError.getArgument()).toString(), fieldError.getResolvableErrors().getFirst().getDefaultMessage())
        );

        return validationErrors;
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ErrorResponse> handleMissingRequestHeaderException(
        MissingRequestHeaderException exception,
        HttpServletRequest request
    ) {
        log.error("{}: {}", exception.getClass().getCanonicalName(), exception.getMessage());

        return buildResponse(
            HttpStatus.BAD_REQUEST,
            exception.getMessage(),
            request.getRequestURI()
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentTypeMismatchException(
        MethodArgumentTypeMismatchException exception,
        HttpServletRequest request
    ) {
        String errMsg = exception.getMessage().contains("java.time.LocalDate")
            ? "Date format must be yyyy-MM-dd" : exception.getMessage();

        log.error("{}: {}", exception.getClass().getCanonicalName(), errMsg);

        return buildResponse(
            HttpStatus.BAD_REQUEST,
            errMsg,
            request.getRequestURI()
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(
        HttpMessageNotReadableException exception,
        HttpServletRequest request
    ) {
        log.error("{}: {}", exception.getClass().getCanonicalName(), exception.getMessage());

        return buildResponse(
            HttpStatus.BAD_REQUEST,
            exception.getMessage(),
            request.getRequestURI()
        );
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleHttpRequestMethodNotSupportedException(
        HttpRequestMethodNotSupportedException exception,
        HttpServletRequest request
    ) {
        log.error("{}: {}", exception.getClass().getCanonicalName(), exception.getMessage());

        return buildResponse(
            HttpStatus.valueOf(exception.getStatusCode().value()),
            exception.getMessage(),
            request.getRequestURI()
        );
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFoundException(
        NoResourceFoundException exception,
        HttpServletRequest request
    ) {
        log.error("{}: {}", exception.getClass().getCanonicalName(), exception.getMessage());

        return buildResponse(
            HttpStatus.valueOf(exception.getStatusCode().value()),
            exception.getMessage(),
            request.getRequestURI()
        );
    }

    // In case unique constraint names are modified, and DataIntegrityViolationException is thrown instead of ApiException
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolationException(
        DataIntegrityViolationException exception,
        HttpServletRequest request
    ) {
        log.error("{}: {}", exception.getClass().getCanonicalName(), exception.getMessage());
        return buildResponse(
            HttpStatus.CONFLICT,
            "Database error: Data integrity or unique constraint violation",
            request.getRequestURI()
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneralException(
        Exception exception,
        HttpServletRequest request
    ) {
        log.error("{}: {}", exception.getClass().getCanonicalName(), exception.getMessage());
        return buildResponse(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "An unexpected error occurred",
            request.getRequestURI()
        );
    }

    private ResponseEntity<ErrorResponse> buildResponse(HttpStatus httpStatus, String message, String path) {
        return ResponseEntity
            .status(httpStatus)
            .body(new ErrorResponse(
                LocalDateTime.now(),
                httpStatus.value(),
                httpStatus.getReasonPhrase(),
                message,
                path
            ));
    }
}
