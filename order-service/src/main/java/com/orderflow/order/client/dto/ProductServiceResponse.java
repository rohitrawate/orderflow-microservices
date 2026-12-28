package com.orderflow.order.client.dto;

import java.math.BigDecimal;

public record ProductServiceResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Integer availableQuantity
) {
}