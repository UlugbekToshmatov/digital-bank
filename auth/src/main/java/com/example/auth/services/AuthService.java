package com.example.auth.services;

import com.example.auth.dtos.UserRegistrationRequest;

import java.util.Map;

public interface AuthService {
    Map<String, Object> createUser(UserRegistrationRequest request);
}
