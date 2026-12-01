package com.gabriel.marketplace.dto;

import com.gabriel.marketplace.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public final class AuthDTO {
    private AuthDTO() {}

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    public record AuthUser(Long id, String name, String email, Role role) {}

    public record LoginResponse(String token, AuthUser user) {}
}
