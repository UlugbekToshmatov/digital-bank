package com.example.commons.exceptions.api;

import org.springframework.http.HttpStatus;

public class VersionMismatchException extends ApiException {
    public VersionMismatchException(Integer currentVersion, Integer expectedVersion) {
        super(
            HttpStatus.PRECONDITION_FAILED,
            String.format("Stale version provided. Current-Version=\"%d\", If-Match=\"%d\"", currentVersion, expectedVersion)
        );
    }
}
