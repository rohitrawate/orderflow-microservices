package com.orderflow.order.dto;

public record CreateOrderRequest(
        Long userId,
        Long productId,
        Integer quantity
) {
}
