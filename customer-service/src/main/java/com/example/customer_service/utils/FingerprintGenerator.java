package com.example.customer_service.utils;

import com.example.customer_service.dtos.CustomerRequest;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class FingerprintGenerator {
    private FingerprintGenerator() {}

    public static String hashCreateRequest(CustomerRequest request) {
        String canonical = String.join("|", request.getFirstName().toLowerCase(), request.getLastName().toLowerCase(),
            request.getEmail().toLowerCase(), request.getPhone(), request.getAddress().toLowerCase());

        return sha256(canonical);
    }

    private static String sha256(String string) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256")
                .digest(string.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));

            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            String errMsg = "Failed to generate hash";
//            log.error("{}: {}", errMsg, e.getMessage());
            throw new RuntimeException(errMsg, e);
        }
    }

}
