package com.orderflow.product.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductHealthController {

    @Value("${server.port}")
    private int serverPort;

    @GetMapping("/health")
    public Map<String, Object> health() {

        return Map.of(
                "service", "PRODUCT-SERVICE",
                "status", "UP",
                "port", serverPort,
                "message", "Product Service is running successfully"
        );
    }
}