package com.example.auth.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth/test")
public class TestController {

    @GetMapping("/public")
    public String openApi() {
        return "Public API";
    }

    @GetMapping("/secure")
    @PreAuthorize("hasAuthority('SCOPE_fdx:users.read')")
    public String secureApi() {
        return "Secure API";
    }

}
