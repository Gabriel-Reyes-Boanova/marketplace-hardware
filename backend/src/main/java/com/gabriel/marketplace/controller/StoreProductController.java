package com.gabriel.marketplace.controller;

import com.gabriel.marketplace.service.StoreProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.gabriel.marketplace.dto.StoreProductsDTO.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/store")
public class StoreProductController {

    private final StoreProductService service;

    @GetMapping
    public ResponseEntity<List<StoreProductResponse>> findAllStoreProducts(){
        return ResponseEntity.ok(service.findAllProducts());
    }

    @GetMapping("/{title}")
    public ResponseEntity<StoreProductResponse> findProductByTitle(@PathVariable String title){
        return ResponseEntity.ok(service.findProductByTitle(title));
    }

    @GetMapping("/{category}")
    public ResponseEntity<List<StoreProductResponse>> findProductsByCategory(@PathVariable String category){
        return ResponseEntity.ok(service.findAllProductsByCategory(category));
    }

    @PostMapping
    public ResponseEntity<StoreProductResponse> createProduct(@Valid @RequestBody StoreProductRequest request){
        StoreProductResponse created = service.createProduct(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @DeleteMapping("/{title}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable String title) {
        service.deleteByTitle(title);
    }
}
