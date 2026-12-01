package com.gabriel.marketplace.service;

import com.gabriel.marketplace.dto.CustomerOrderDTO.*;
import com.gabriel.marketplace.entity.*;
import com.gabriel.marketplace.exception.ResourceNotFoundException;
import com.gabriel.marketplace.repository.AppUserRepository;
import com.gabriel.marketplace.repository.CustomerOrderRepository;
import com.gabriel.marketplace.repository.StoreProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerOrderService {
    private final CustomerOrderRepository repository;
    private final AppUserRepository userRepository;
    private final StoreProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<OrderResponse> findAll(AppUser currentUser) {
        List<CustomerOrder> orders = switch (currentUser.getRole()) {
            case ADMIN -> repository.findAll();
            case SELLER -> repository.findAllBySellerIdOrderByCreatedAtDesc(currentUser.getId());
            case CUSTOMER -> repository.findAllByCustomerIdOrderByCreatedAtDesc(currentUser.getId());
        };
        return orders.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse findById(Long id, AppUser currentUser) {
        CustomerOrder order = getOrder(id);
        assertCanView(order, currentUser);
        return toResponse(order);
    }

    @Transactional
    public OrderResponse create(CreateOrderRequest request, AppUser currentUser) {
        if (currentUser.getRole() != Role.CUSTOMER && currentUser.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Apenas clientes podem criar pedidos.");
        }
        Long customerId = currentUser.getRole() == Role.ADMIN ? request.customerId() : currentUser.getId();
        AppUser customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado: " + request.customerId()));
        AppUser seller = userRepository.findById(request.sellerId())
                .orElseThrow(() -> new ResourceNotFoundException("Vendedor não encontrado: " + request.sellerId()));

        if (!customer.isActive() || customer.getRole() != Role.CUSTOMER) {
            throw new IllegalArgumentException("O usuário informado não é um cliente ativo.");
        }
        if (!seller.isActive() || (seller.getRole() != Role.SELLER && seller.getRole() != Role.ADMIN)) {
            throw new IllegalArgumentException("O usuário informado não é um vendedor ativo.");
        }

        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();

        for (CreateOrderItemRequest itemRequest : request.items()) {
            StoreProduct product = productRepository.findByIdForUpdate(itemRequest.storeProductId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Produto não encontrado: " + itemRequest.storeProductId()));
            if (!product.getActive()) {
                throw new IllegalArgumentException("O produto não está disponível: " + product.getTitle());
            }
            if (!product.getSeller().getId().equals(seller.getId())) {
                throw new IllegalArgumentException("Todos os produtos do pedido devem pertencer ao vendedor informado.");
            }
            if (product.getStockQuantity() < itemRequest.quantity()) {
                throw new IllegalArgumentException("Estoque insuficiente para: " + product.getTitle());
            }

            product.setStockQuantity(product.getStockQuantity() - itemRequest.quantity());
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(itemRequest.quantity())));
            items.add(OrderItem.builder()
                    .storeProduct(product)
                    .productTitleSnapshot(product.getTitle())
                    .unitPrice(product.getPrice())
                    .quantity(itemRequest.quantity())
                    .build());
        }

        CustomerOrder saved = CustomerOrder.builder()
                .customer(customer)
                .seller(seller)
                .status(OrderStatus.PENDING)
                .totalAmount(total)
                .items(items)
                .build();
        saved.getItems().forEach(item -> item.setOrder(saved));
        return toResponse(repository.save(saved));
    }

    @Transactional
    public OrderResponse updateStatus(Long id, OrderStatus nextStatus, AppUser currentUser) {
        CustomerOrder order = repository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado: " + id));
        if (currentUser.getRole() != Role.ADMIN
                && (currentUser.getRole() != Role.SELLER
                || !order.getSeller().getId().equals(currentUser.getId()))) {
            throw new AccessDeniedException("Você não pode atualizar este pedido.");
        }
        OrderStatus current = order.getStatus();
        boolean validTransition = (current == OrderStatus.PENDING
                && (nextStatus == OrderStatus.CONFIRMED || nextStatus == OrderStatus.CANCELLED))
                || (current == OrderStatus.CONFIRMED
                && (nextStatus == OrderStatus.COMPLETED || nextStatus == OrderStatus.CANCELLED));
        if (!validTransition) {
            throw new IllegalArgumentException("Transição de status inválida: " + current + " -> " + nextStatus);
        }
        if (nextStatus == OrderStatus.CANCELLED) {
            order.getItems().forEach(item -> {
                StoreProduct product = productRepository.findByIdForUpdate(item.getStoreProduct().getId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Produto não encontrado: " + item.getStoreProduct().getId()));
                product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
            });
        }
        order.updateStatus(nextStatus);
        return toResponse(order);
    }

    private CustomerOrder getOrder(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado: " + id));
    }

    private void assertCanView(CustomerOrder order, AppUser currentUser) {
        boolean allowed = currentUser.getRole() == Role.ADMIN
                || (currentUser.getRole() == Role.SELLER
                && order.getSeller().getId().equals(currentUser.getId()))
                || (currentUser.getRole() == Role.CUSTOMER
                && order.getCustomer().getId().equals(currentUser.getId()));
        if (!allowed) {
            throw new AccessDeniedException("Você não pode visualizar este pedido.");
        }
    }

    private OrderResponse toResponse(CustomerOrder order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(item -> new OrderItemResponse(item.getId(), item.getStoreProduct().getId(),
                        item.getProductTitleSnapshot(), item.getUnitPrice(), item.getQuantity()))
                .toList();
        return new OrderResponse(order.getId(), order.getCustomer().getId(), order.getCustomer().getName(),
                order.getSeller().getId(), order.getSeller().getName(), order.getStatus(),
                order.getTotalAmount(), order.getCreatedAt(), items);
    }
}
