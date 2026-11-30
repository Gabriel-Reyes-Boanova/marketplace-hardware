package com.gabriel.marketplace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

public final class CategoryDTO {
    private CategoryDTO() {}

    public record CategoryRequest(
            @NotBlank @Size(max = 100) String name,
            String description
    ) {}

    public record CategoryResponse(Long id, String name, String description,
                                   OffsetDateTime createdAt, OffsetDateTime updatedAt) {}
}
