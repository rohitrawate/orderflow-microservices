package com.orderflow.order.dto;

import com.orderflow.order.model.OrderStatus;

public record UpdateOrderRequest(
        Integer quantity,
        OrderStatus status
) {
}
