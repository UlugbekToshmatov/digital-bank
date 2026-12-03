package com.example.customer_service.utils;

import com.example.commons.exceptions.api.InvalidArgumentException;
import com.example.commons.exceptions.api.MissingRequiredArgumentException;
import org.springframework.http.HttpHeaders;

public final class ETagUtils {
    private ETagUtils() {}

    public static String fromVersion(Integer version) {
        return "\"" + version + "\"";
    }

    public static Integer extractVersion(String ifMatch) {
        if (ifMatch == null) {
            throw new MissingRequiredArgumentException(
                String.format("Required header '%s' must be provided", HttpHeaders.IF_MATCH)
            );
        }

        if (!ifMatch.matches("\"\\d+\"")) {
            throw new InvalidArgumentException(
                String.format("Required header '%s' must be Integer within quotes, e.g., \"1\"", HttpHeaders.IF_MATCH)
            );
        }

        return Integer.valueOf(
            ifMatch.substring(1, ifMatch.length() - 1)
        );
    }
}
