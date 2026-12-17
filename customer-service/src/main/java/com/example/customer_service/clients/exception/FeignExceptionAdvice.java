package com.example.customer_service.clients.exception;

import feign.FeignException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class FeignExceptionAdvice {

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Map<String, Object>> handle(FeignException ex) {
        int status = ex.status() > 0 ? ex.status() : 502;   // -1 means connection failure
        return ResponseEntity.status(status).body(Map.of(
            "status", status,
            "error", "Upstream service error",
            "message", "Auth service call failed"));
    }
}
