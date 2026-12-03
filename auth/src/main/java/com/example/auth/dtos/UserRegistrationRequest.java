package com.example.auth.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserRegistrationRequest {
    @NotBlank(message = "email must be provided")
    @Email(message = "Invalid email address")
    private String email;

    @NotBlank(message = "Password must be provided")
    private String password;

    @NotBlank(message = "Customer externalId must be provided")
    private String customerExternalId;
}
