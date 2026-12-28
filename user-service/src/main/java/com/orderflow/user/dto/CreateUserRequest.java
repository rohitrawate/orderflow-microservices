package com.orderflow.user.dto;

public record CreateUserRequest(

        String name,

        String email,

        String phone

) {
}