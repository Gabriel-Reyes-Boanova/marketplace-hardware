package com.gabriel.marketplace.controller;

import com.gabriel.marketplace.dto.ExternalProductDTO.ExternalProductRequest;
import com.gabriel.marketplace.dto.ExternalProductDTO.ExternalProductResponse;
import com.gabriel.marketplace.service.ExternalProductCatalogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/external-products")
@RequiredArgsConstructor
public class ExternalProductController {
    private final ExternalProductCatalogService service;

    @GetMapping
    public List<ExternalProductResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ExternalProductResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<ExternalProductResponse> create(@Valid @RequestBody ExternalProductRequest request) {
        ExternalProductResponse product = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(product.id()).toUri();
        return ResponseEntity.created(location).body(product);
    }

    @PutMapping("/{id}")
    public ExternalProductResponse update(@PathVariable Long id,
                                          @Valid @RequestBody ExternalProductRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
