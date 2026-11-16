package com.example.customer_service.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CustomerUpdateRequest {
    @NotBlank(message = "First name must be provided")
    @Size(max = 80, message = "First name must not exceed 80 characters")
    private String firstName;

    @NotBlank(message = "Last name must be provided")
    @Size(max = 80, message = "Last name must not exceed 80 characters")
    private String lastName;

    @Email
    @NotBlank(message = "Email name must be provided")
    @Size(max = 254, message = "Email name must not exceed 254 characters")
    private String email;

    @Pattern(
        regexp = "^\\+[1-9]\\d{1,14}$",
        message = "Phone number must be in E.164 format"
    )
    @NotBlank(message = "Phone number must be provided")
    private String phone;
}
