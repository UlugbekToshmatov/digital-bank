package com.example.customer_service.clients.config;

import feign.RequestInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Objects;

public class AuthClientConfig {

    @Bean
    public RequestInterceptor auth0M2mRequestInterceptor() {
        return requestTemplate -> {
            // Get current HTTP request (bound to thread)
            HttpServletRequest request =
                ((ServletRequestAttributes) Objects.requireNonNull(RequestContextHolder.getRequestAttributes()))
                    .getRequest();

            String bearerToken = request.getHeader(HttpHeaders.AUTHORIZATION);

            requestTemplate.header(HttpHeaders.AUTHORIZATION, bearerToken);
        };
    }
}
