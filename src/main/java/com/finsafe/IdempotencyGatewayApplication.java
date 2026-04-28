package com.finsafe;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class IdempotencyGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(IdempotencyGatewayApplication.class, args);
        System.out.println("Server running on http://localhost:8080");
    }
}
