package com.gabriel.marketplace.controller;

import com.gabriel.marketplace.dto.AppUserDTO.CreateRequest;
import com.gabriel.marketplace.dto.AppUserDTO.UserResponse;
import com.gabriel.marketplace.entity.AppUser;
import com.gabriel.marketplace.service.AppUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class AppUserController {
    private final AppUserService service;

    @GetMapping
    public List<UserResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public UserResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateRequest request) {
        UserResponse user = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(user.id()).toUri();
        return ResponseEntity.created(location).body(user);
    }

    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody CreateRequest request,
                               @AuthenticationPrincipal AppUser currentUser) {
        preventSelfManagement(id, currentUser);
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Long id,
                                           @AuthenticationPrincipal AppUser currentUser) {
        preventSelfManagement(id, currentUser);
        service.deactivate(id);
        return ResponseEntity.noContent().build();
    }

    private void preventSelfManagement(Long id, AppUser currentUser) {
        if (id.equals(currentUser.getId())) {
            throw new IllegalArgumentException("Não é permitido alterar ou desativar a própria conta.");
        }
    }
}
