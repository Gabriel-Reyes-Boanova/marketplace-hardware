package com.gabriel.marketplace.dto;

import com.gabriel.marketplace.entity.OrderStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public final class CustomerOrderDTO {
    private CustomerOrderDTO() {}

    public record CreateOrderRequest(
            @NotNull @Positive Long customerId,
            @NotNull @Positive Long sellerId,
            @NotEmpty List<@Valid CreateOrderItemRequest> items
    ) {}

    public record CreateOrderItemRequest(
            @NotNull @Positive Long storeProductId,
            @NotNull @Positive Integer quantity
    ) {}

    public record UpdateOrderStatusRequest(@NotNull OrderStatus status) {}

    public record OrderItemResponse(
            Long id,
            Long storeProductId,
            String productTitle,
            BigDecimal unitPrice,
            Integer quantity
    ) {}

    public record OrderResponse(
            Long id,
            Long customerId,
            String customerName,
            Long sellerId,
            String sellerName,
            OrderStatus status,
            BigDecimal totalAmount,
            OffsetDateTime createdAt,
            List<OrderItemResponse> items
    ) {}
}
