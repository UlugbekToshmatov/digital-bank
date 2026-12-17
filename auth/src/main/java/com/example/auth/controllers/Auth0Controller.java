package com.example.auth.controllers;

import com.example.auth.dtos.UserRegistrationRequest;
import com.example.auth.services.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class Auth0Controller {
    private final AuthService authService;


    @PostMapping("")
    @PreAuthorize("hasAuthority('SCOPE_admin:users.write')")
    public ResponseEntity<Map<String, Object>> createUser(@RequestBody @Valid UserRegistrationRequest request) {
        Map<String, Object> newUser = authService.createUser(request);

        return ResponseEntity.ok(newUser);
    }
}
