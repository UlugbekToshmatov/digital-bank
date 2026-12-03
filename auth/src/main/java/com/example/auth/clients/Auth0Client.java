package com.example.auth.clients;

import com.example.auth.dtos.client.Auth0TokenResponse;
import com.example.auth.dtos.client.CachedToken;
import com.example.auth.dtos.client.UserCreateRequest;
import com.example.commons.exceptions.auth0.*;
import com.example.commons.utils.RestTemplateUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

@Slf4j
@Component
@RequiredArgsConstructor
public class Auth0Client {
    private final RestTemplateUtils restTemplateUtils;
    private static final long TOKEN_EXPIRY_BUFFER_SECONDS = 30;

    // Auth0 domain (tenant base URL), e.g., https://dev-wgk04dj5v68sbhre.us.auth0.com
    @Value("${auth0.domain}")
    private String domain;

    // Client ID of the Machine-to-Machine application authorized to call the Management API
    @Value("${auth0.mgmt.client-id}")
    private String clientId;

    // Client Secret of the Machine-to-Machine application
    @Value("${auth0.mgmt.client-secret}")
    private String clientSecret;

    // Audience for the Auth0 Management API, usually https://YOUR_TENANT_DOMAIN/api/v2/
    @Value("${auth0.mgmt.audience}")
    private String mgmtAudience;

    // ID for CUSTOMER_ROLE
    @Value("${auth0.mgmt.role-id}")
    private String roleId;

    // Cached access token to avoid fetching a new one for every request
    // Expiry time (in seconds since epoch) that indicates when the cached token expires
    private volatile CachedToken cachedToken;


    public Map<String, Object> createUser(UserCreateRequest userCreateRequest, String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);

        ResponseEntity<Map> response = executeAuth0Request(
            () -> restTemplateUtils.execute(
                domain + "/api/v2/users",
                userCreateRequest,
                headers,
                HttpMethod.POST,
                Map.class,
                false,
                true
            )
        );

        if (response.getBody() == null || response.getBody().get("user_id") == null)
            throw new Auth0ResponseException("Auth0 returned an invalid user creation response");

        return (Map<String, Object>) response.getBody();
    }

    public void assignRole(String userId, String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);

        executeAuth0Request(
            () -> restTemplateUtils.execute(
                domain + "/api/v2/users/" + userId + "/roles",
                Map.of("roles", List.of(roleId)),
                headers,
                HttpMethod.POST,
                Void.class,
                false,
                true
            )
        );

        log.info("Successfully assigned role to Auth0 user with ID='{}'", userId);
    }

    // Obtains a valid bearer token for Auth0 Management API calls. If a valid token is already cached and not near
    // expiry, that token is returned. Otherwise, a POST request is made to /oauth/token to fetch a new one.
    public String getAccessToken() {
        CachedToken token = cachedToken;

        if (isValid(token))
            return token.token();

        synchronized (this) {
            token = cachedToken;

            if (isValid(token))
                return token.token();

            token = acquireNewToken();
            cachedToken = token;

            return token.token();
        }
    }

    private CachedToken acquireNewToken() {
        ResponseEntity<Auth0TokenResponse> response = executeAuth0Request(
            () -> restTemplateUtils.execute(
                domain + "/oauth/token",
                getTokenRequestBody(),
                null,
                HttpMethod.POST,
                Auth0TokenResponse.class,
                false,
                false
            )
        );

        Auth0TokenResponse responseBody = response.getBody();
        if (
            responseBody == null
                || responseBody.accessToken() == null || responseBody.accessToken().isBlank()
                || responseBody.expiresIn() == null || responseBody.expiresIn() <= 0
        )
            throw new Auth0AccessTokenAcquisitionException();

        long expiresAtSec = System.currentTimeMillis() / 1000 + responseBody.expiresIn();
        log.info("Successfully acquired new Auth0 access token from Management API");

        return new CachedToken(responseBody.accessToken(), expiresAtSec);
    }

    private boolean isValid(CachedToken cachedToken) {
        return cachedToken != null && !cachedToken.token().isBlank()
            && System.currentTimeMillis()/1000 < cachedToken.expiresAtSec() - TOKEN_EXPIRY_BUFFER_SECONDS;
    }

    private Map<String, Object> getTokenRequestBody() {
        return Map.of(
            "grant_type", "client_credentials",
            "client_id", clientId,
            "client_secret", clientSecret,
            "audience", mgmtAudience
        );
    }

    private <T> ResponseEntity<T> executeAuth0Request(
        Supplier<ResponseEntity<T>> request
    ) {
        try {
            return request.get();

        } catch (RestClientResponseException e) {
            throw translateHttpException(e);

        } catch (ResourceAccessException e) {
            throw new Auth0UnavailableException(
                "Unable to communicate with Auth0",
                e
            );

        } catch (RestClientException e) {
            throw new Auth0IntegrationException(
                "Unexpected error during Auth0 communication",
                e
            );
        }
    }

    private Auth0IntegrationException translateHttpException(
        RestClientResponseException e
    ) {
        int status = e.getStatusCode().value();

        // Never log the raw response body or exception message:
        // it may contain sensitive Auth0 information.
        log.error(
            "Auth0 request failed. HTTP status={}",
            status
        );

        return switch (status) {
            case 401 -> new Auth0AuthenticationException(
                "Auth0 rejected the Management API credentials",
                e
            );

            case 403 -> new Auth0AuthorizationException(
                "Insufficient permissions for Auth0 Management API",
                e
            );

            case 429 -> new Auth0RateLimitException(
                "Auth0 Management API rate limit exceeded",
                e,
                extractRetryAfter(e)
            );

            case 400, 404, 409, 422 -> new Auth0RequestException(
                HttpStatus.valueOf(status),
                "Auth0 rejected the request",
                e
            );

            default -> {
                if (status >= 500) {
                    yield new Auth0UnavailableException(
                        "Auth0 Management API is temporarily unavailable",
                        e
                    );
                }

                yield new Auth0IntegrationException(
                    "Unexpected Auth0 HTTP response",
                    e
                );
            }
        };
    }

    private Duration extractRetryAfter(RestClientResponseException e) {
        String retryAfter = e.getResponseHeaders() != null
            ? e.getResponseHeaders().getFirst(HttpHeaders.RETRY_AFTER)
            : null;

        if (retryAfter != null) {
            try {
                return Duration.ofSeconds(
                    Math.max(0, Long.parseLong(retryAfter))
                );
            } catch (NumberFormatException ignored) {
                try {
                    Instant retryAt = ZonedDateTime.parse(
                        retryAfter,
                        DateTimeFormatter.RFC_1123_DATE_TIME
                    ).toInstant();

                    return Duration.between(
                        Instant.now(),
                        retryAt
                    ).isNegative()
                        ? Duration.ZERO
                        : Duration.between(Instant.now(), retryAt);

                } catch (DateTimeParseException ignoredAgain) {
                    log.warn("Auth0 returned an invalid Retry-After header");
                }
            }
        }

        // Fallback to Auth0's rate-limit reset timestamp.
        String reset = e.getResponseHeaders() != null
            ? e.getResponseHeaders().getFirst("X-RateLimit-Reset")
            : null;

        if (reset != null) {
            try {
                return Duration.between(
                    Instant.now(),
                    Instant.ofEpochSecond(Long.parseLong(reset))
                ).isNegative()
                    ? Duration.ZERO
                    : Duration.between(
                    Instant.now(),
                    Instant.ofEpochSecond(Long.parseLong(reset))
                );
            } catch (NumberFormatException ignored) {
                log.warn("Auth0 returned an invalid rate-limit reset header");
            }
        }

        return Duration.ofSeconds(1);
    }
}
