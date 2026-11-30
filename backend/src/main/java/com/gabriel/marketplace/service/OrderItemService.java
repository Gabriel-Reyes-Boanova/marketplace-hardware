package com.gabriel.marketplace.service;

import com.gabriel.marketplace.dto.OrderItemDTO.OrderItemResponse;
import com.gabriel.marketplace.entity.OrderItem;
import com.gabriel.marketplace.exception.ResourceNotFoundException;
import com.gabriel.marketplace.repository.OrderItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderItemService {
    private final OrderItemRepository repository;

    @Transactional(readOnly = true)
    public List<OrderItemResponse> findAll(Long orderId) {
        List<OrderItem> items = orderId == null
                ? repository.findAll()
                : repository.findAllByOrderId(orderId);
        return items.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrderItemResponse findById(Long id) {
        OrderItem item = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item do pedido não encontrado: " + id));
        return toResponse(item);
    }

    private OrderItemResponse toResponse(OrderItem item) {
        return new OrderItemResponse(item.getId(), item.getOrder().getId(),
                item.getStoreProduct().getId(), item.getProductTitleSnapshot(),
                item.getUnitPrice(), item.getQuantity());
    }
}
