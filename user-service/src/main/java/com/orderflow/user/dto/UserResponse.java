package com.orderflow.user.dto;

public record UserResponse(
        Long id,
        String name,
        String email,
        String phone
) {
}