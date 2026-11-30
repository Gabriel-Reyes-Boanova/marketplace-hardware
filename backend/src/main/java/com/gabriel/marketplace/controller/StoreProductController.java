package com.gabriel.marketplace.controller;

import com.gabriel.marketplace.dto.StoreProductsDTO.StoreProductRequest;
import com.gabriel.marketplace.dto.StoreProductsDTO.StoreProductResponse;
import com.gabriel.marketplace.service.StoreProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class StoreProductController {
    private final StoreProductService service;

    @GetMapping
    public List<StoreProductResponse> findAll(@RequestParam(required = false) Long sellerId) {
        return sellerId == null ? service.findAll() : service.findBySeller(sellerId);
    }

    @GetMapping("/{id}")
    public StoreProductResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<StoreProductResponse> create(@Valid @RequestBody StoreProductRequest request) {
        StoreProductResponse product = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(product.id()).toUri();
        return ResponseEntity.created(location).body(product);
    }

    @PutMapping("/{id}")
    public StoreProductResponse update(@PathVariable Long id, @Valid @RequestBody StoreProductRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        service.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
