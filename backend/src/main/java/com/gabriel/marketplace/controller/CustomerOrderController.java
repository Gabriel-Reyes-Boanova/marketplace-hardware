package com.gabriel.marketplace.controller;

import com.gabriel.marketplace.dto.CustomerOrderDTO.*;
import com.gabriel.marketplace.entity.AppUser;
import com.gabriel.marketplace.service.CustomerOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class CustomerOrderController {
    private final CustomerOrderService service;

    @GetMapping
    public List<OrderResponse> findAll(@AuthenticationPrincipal AppUser user) {
        return service.findAll(user);
    }

    @GetMapping("/{id}")
    public OrderResponse findById(@PathVariable Long id, @AuthenticationPrincipal AppUser user) {
        return service.findById(id, user);
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request,
                                                 @AuthenticationPrincipal AppUser user) {
        OrderResponse order = service.create(request, user);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(order.id()).toUri();
        return ResponseEntity.created(location).body(order);
    }

    @PatchMapping("/{id}/status")
    public OrderResponse updateStatus(@PathVariable Long id,
                                      @Valid @RequestBody UpdateOrderStatusRequest request,
                                      @AuthenticationPrincipal AppUser user) {
        return service.updateStatus(id, request.status(), user);
    }
}
