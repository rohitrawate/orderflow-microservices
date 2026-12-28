package com.orderflow.order.client.dto;

public record UserServiceResponse(
        Long id,
        String name,
        String email,
        String phone
) {
}