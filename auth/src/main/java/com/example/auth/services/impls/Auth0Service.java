package com.example.auth.services.impls;

import com.example.auth.clients.Auth0Client;
import com.example.auth.dtos.UserRegistrationRequest;
import com.example.auth.dtos.client.UserCreateRequest;
import com.example.auth.services.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class Auth0Service implements AuthService {
    private final Auth0Client auth0Client;


    @Override
    public Map<String, Object> createUser(UserRegistrationRequest registrationRequest) {
        String accessToken = auth0Client.getAccessToken();
        Map<String, Object> newUser = auth0Client.createUser(new UserCreateRequest(registrationRequest), accessToken);
        auth0Client.assignRole((String) newUser.get("user_id"), accessToken);

        return newUser;
    }
}
