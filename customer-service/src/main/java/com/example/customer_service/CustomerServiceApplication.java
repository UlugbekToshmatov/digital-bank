package com.example.customer_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

// Scan "com.example.commons" to correctly detect GlobalExceptionHandler, exceptions, etc.
@SpringBootApplication(scanBasePackages = {
	"com.example.customer_service",
	"com.example.commons",
	"com.example.security"
})
@EnableFeignClients
public class CustomerServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(CustomerServiceApplication.class, args);
	}

}
