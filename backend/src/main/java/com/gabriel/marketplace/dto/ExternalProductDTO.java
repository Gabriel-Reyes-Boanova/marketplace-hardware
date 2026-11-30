package com.gabriel.marketplace.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public final class ExternalProductDTO {
    private ExternalProductDTO() {}

    public record ExternalProductRequest(
            @NotBlank @Size(max = 80) String provider,
            @NotBlank @Size(max = 120) String externalProductId,
            @NotBlank @Size(max = 200) String title,
            String description,
            String imageUrl,
            @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal sourcePrice,
            Long categoryId
    ) {}

    public record ExternalProductResponse(
            Long id,
            String provider,
            String externalProductId,
            String title,
            String description,
            String imageUrl,
            BigDecimal sourcePrice,
            Long categoryId,
            String categoryName,
            OffsetDateTime lastSyncedAt,
            OffsetDateTime createdAt
    ) {}

    public record PublishCatalogProductRequest(
            @NotNull @Positive Long sellerId,
            @NotBlank @Size(max = 200) String title,
            String description,
            String imageUrl,
            @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal price,
            @NotNull @Min(0) Integer stockQuantity
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DummyJsonProductsResponse(
            List<DummyJsonProductResponse> products,
            Integer total,
            Integer skip,
            Integer limit
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DummyJsonProductResponse(
            Long id,
            String title,
            String description,
            String category,
            String brand,
            BigDecimal price,
            String thumbnail,
            List<String> images,
            BigDecimal rating,
            Integer stock
    ) {}
}
