package com.gabriel.marketplace.controller;

import com.gabriel.marketplace.dto.AuthDTO.LoginRequest;
import com.gabriel.marketplace.dto.AuthDTO.AuthUser;
import com.gabriel.marketplace.dto.AuthDTO.LoginResponse;
import com.gabriel.marketplace.entity.AppUser;
import com.gabriel.marketplace.service.JwtTokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {

            Authentication authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(
                            request.email().trim().toLowerCase(), request.password()));

            AppUser user = (AppUser) authentication.getPrincipal();

            return ResponseEntity.ok(new LoginResponse(jwtTokenService.createToken(user), toAuthUser(user)));

        } catch (BadCredentialsException | AccountStatusException exception) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "E-mail ou senha inválidos."));
        }
    }

    @GetMapping("/me")
    public AuthUser me(@org.springframework.security.core.annotation.AuthenticationPrincipal AppUser user) {
        return toAuthUser(user);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent().build();
    }

    private AuthUser toAuthUser(AppUser user) {
        return new AuthUser(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}
