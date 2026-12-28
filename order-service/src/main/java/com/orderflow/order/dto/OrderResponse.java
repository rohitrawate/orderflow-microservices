package com.orderflow.order.dto;

import com.orderflow.order.model.OrderStatus;

public record OrderResponse(
        Long id,
        Long userId,
        Long productId,
        Integer quantity,
        OrderStatus status
) {
}
