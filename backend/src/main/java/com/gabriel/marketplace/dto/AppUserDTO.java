package com.gabriel.marketplace.dto;

import com.gabriel.marketplace.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

public final class AppUserDTO {
    private AppUserDTO() {}

    public record CreateRequest(
            @NotBlank @Size(max = 120) String name,
            @NotBlank @Email @Size(max = 180) String email,
            @NotBlank @Size(min = 6, max = 72) String password,
            @NotNull Role role
    ) {}

    public record UserResponse(Long id, String name, String email, Role role,
                               boolean active, OffsetDateTime createdAt) {}
}
