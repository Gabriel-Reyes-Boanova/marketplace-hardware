package com.gabriel.marketplace.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public final class StoreProductsDTO {
    private StoreProductsDTO() {}

    public record StoreProductRequest(
            @NotNull @Positive Long sellerId,
            Long externalProductId,
            @NotBlank @Size(max = 200) String title,
            String description,
            String imageUrl,
            @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal price,
            @NotNull @Min(0) Integer stockQuantity
    ) {}

    public record StoreProductResponse(
            Long id,
            Long sellerId,
            String sellerName,
            Long externalProductId,
            String title,
            String description,
            String imageUrl,
            BigDecimal price,
            Integer stockQuantity,
            Boolean active,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt
    ) {}
}
