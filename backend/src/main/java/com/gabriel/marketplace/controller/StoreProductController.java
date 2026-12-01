package com.gabriel.marketplace.controller;

import com.gabriel.marketplace.dto.StoreProductsDTO.StoreProductRequest;
import com.gabriel.marketplace.dto.StoreProductsDTO.StoreProductResponse;
import com.gabriel.marketplace.entity.AppUser;
import com.gabriel.marketplace.entity.Role;
import com.gabriel.marketplace.service.StoreProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class StoreProductController {
    private final StoreProductService service;

    @GetMapping
    public List<StoreProductResponse> findAll(@AuthenticationPrincipal AppUser user) {
        return user.getRole() == Role.ADMIN ? service.findAllIncludingInactive() : service.findAll();
    }

    @GetMapping("/export")
    public ResponseEntity<List<StoreProductResponse>> exportAll() {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("produtos.json").build().toString())
                .body(service.findAllIncludingInactive());
    }

    @GetMapping("/mine")
    public List<StoreProductResponse> findMine(@AuthenticationPrincipal AppUser user) {
        return service.findBySeller(user.getId());
    }

    @GetMapping("/{id}")
    public StoreProductResponse findById(@PathVariable Long id, @AuthenticationPrincipal AppUser user) {
        return service.findById(id, user);
    }

    @PostMapping
    public ResponseEntity<StoreProductResponse> create(@Valid @RequestBody StoreProductRequest request,
                                                        @AuthenticationPrincipal AppUser user) {
        StoreProductResponse product = service.create(request, user);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(product.id()).toUri();
        return ResponseEntity.created(location).body(product);
    }

    @PutMapping("/{id}")
    public StoreProductResponse update(@PathVariable Long id, @Valid @RequestBody StoreProductRequest request,
                                       @AuthenticationPrincipal AppUser user) {
        return service.update(id, request, user);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Long id, @AuthenticationPrincipal AppUser user) {
        service.deactivate(id, user);
        return ResponseEntity.noContent().build();
    }
}
