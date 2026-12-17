package com.example.customer_service.clients;

import com.example.customer_service.clients.config.AuthClientConfig;
import com.example.customer_service.clients.dto.CreateAuthUserRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(
    name = "auth-service",
    url = "${auth.service.url}",
    configuration = AuthClientConfig.class
)
public interface AuthClient {

    @PostMapping("/api/v1/auth")
    Map<String, Object> createUser(@RequestBody CreateAuthUserRequest request);
}
