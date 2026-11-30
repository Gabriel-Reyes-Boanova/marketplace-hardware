package com.gabriel.marketplace.controller;

import com.gabriel.marketplace.dto.OrderItemDTO.OrderItemResponse;
import com.gabriel.marketplace.service.OrderItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/order-items")
@RequiredArgsConstructor
public class OrderItemController {
    private final OrderItemService service;

    @GetMapping
    public List<OrderItemResponse> findAll(@RequestParam(required = false) Long orderId) {
        return service.findAll(orderId);
    }

    @GetMapping("/{id}")
    public OrderItemResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }
}
