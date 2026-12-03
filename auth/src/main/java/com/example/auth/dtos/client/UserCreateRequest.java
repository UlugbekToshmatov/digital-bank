package com.example.auth.dtos.client;

import com.example.auth.dtos.UserRegistrationRequest;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserCreateRequest {
    private String email;
    private String password;
    private String connection;
    @JsonProperty("app_metadata")
    private AppMetadata appMetadata;


    public UserCreateRequest(UserRegistrationRequest registrationRequest) {
        this.email = registrationRequest.getEmail();
        this.password = registrationRequest.getPassword();
        this.connection = "Username-Password-Authentication";
        this.appMetadata = new AppMetadata(registrationRequest.getCustomerExternalId());
    }


    @Getter
    @Setter
    public static class AppMetadata {
        @JsonProperty("customer_id")
        private String customerId;


        public AppMetadata(String customerId) {
            this.customerId = customerId;
        }
    }
}
