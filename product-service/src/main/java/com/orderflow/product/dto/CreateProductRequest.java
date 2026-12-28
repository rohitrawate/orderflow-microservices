package com.orderflow.product.dto;

import java.math.BigDecimal;

public record CreateProductRequest(

        String name,

        String description,

        BigDecimal price,

        Integer availableQuantity

) {
}