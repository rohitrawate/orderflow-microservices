package com.orderflow.user.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserHealthController {

    @Value("${server.port}")
    private int serverPort;

    @GetMapping("/health")
    public Map<String, Object> health() {

        return Map.of(
                "service", "USER-SERVICE",
                "status", "UP",
                "port", serverPort,
                "message", "User Service is running successfully"
        );
    }
}