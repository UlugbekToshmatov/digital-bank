package com.example.auth;

import com.example.security.DefaultSecurityConfig;
import com.example.security.FeignTokenRelayConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@ComponentScan(basePackages = {
    "com.example.auth",
    "com.example.commons",
    "com.example.observability",
    "com.example.security"
})
@EnableFeignClients
@Import({DefaultSecurityConfig.class, FeignTokenRelayConfig.class})
public class AuthApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
    }
}