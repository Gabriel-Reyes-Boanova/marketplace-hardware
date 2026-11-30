package com.gabriel.marketplace.dto;

import java.math.BigDecimal;

public final class OrderItemDTO {
    private OrderItemDTO() {}

    public record OrderItemResponse(
            Long id,
            Long orderId,
            Long storeProductId,
            String productTitle,
            BigDecimal unitPrice,
            Integer quantity
    ) {}
}
