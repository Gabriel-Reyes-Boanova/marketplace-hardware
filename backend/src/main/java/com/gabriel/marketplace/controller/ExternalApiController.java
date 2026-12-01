package com.gabriel.marketplace.controller;

import com.gabriel.marketplace.dto.ExternalProductDTO.DummyJsonProductResponse;
import com.gabriel.marketplace.dto.ExternalProductDTO.PublishCatalogProductRequest;
import com.gabriel.marketplace.dto.StoreProductsDTO.StoreProductResponse;
import com.gabriel.marketplace.entity.AppUser;
import com.gabriel.marketplace.service.CatalogPublishingService;
import com.gabriel.marketplace.service.DummyJsonProductsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/catalog/products")
@RequiredArgsConstructor
public class ExternalApiController {

    private final DummyJsonProductsService service;
    private final CatalogPublishingService publishingService;

    @GetMapping
    public List<DummyJsonProductResponse> findAllProducts(
            @RequestParam(required = false) String category) {
        return service.findByCategory(category);
    }

    @GetMapping("/{id}")
    public DummyJsonProductResponse findProductById(@PathVariable Integer id) {
        return service.findById(id);
    }

    @GetMapping("/categories")
    public List<String> findCategories() {
        return service.findCategories();
    }

    @PostMapping("/{id}/publish")
    public ResponseEntity<StoreProductResponse> publishProduct(
            @PathVariable Integer id,
            @Valid @RequestBody PublishCatalogProductRequest request,
            @AuthenticationPrincipal AppUser user) {
        if (user.getRole() == com.gabriel.marketplace.entity.Role.ADMIN && request.sellerId() == null) {
            throw new IllegalArgumentException("Selecione o vendedor que receberá o produto.");
        }
        StoreProductResponse product = publishingService.publish(id, request, user);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/products/{productId}")
                .buildAndExpand(product.id()).toUri();
        return ResponseEntity.created(location).body(product);
    }
}