package com.orderflow.order.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderHealthController {

    @Value("${server.port}")
    private int serverPort;

    @GetMapping("/health")
    public Map<String, Object> health() {

        return Map.of(
                "service", "ORDER-SERVICE",
                "status", "UP",
                "port", serverPort,
                "message", "Order Service is running successfully"
        );
    }
}