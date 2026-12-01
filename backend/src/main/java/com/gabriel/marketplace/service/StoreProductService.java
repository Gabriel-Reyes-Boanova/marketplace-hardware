package com.gabriel.marketplace.service;

import com.gabriel.marketplace.dto.StoreProductsDTO.StoreProductRequest;
import com.gabriel.marketplace.dto.StoreProductsDTO.StoreProductResponse;
import com.gabriel.marketplace.entity.AppUser;
import com.gabriel.marketplace.entity.ExternalProduct;
import com.gabriel.marketplace.entity.Role;
import com.gabriel.marketplace.entity.StoreProduct;
import com.gabriel.marketplace.exception.ResourceNotFoundException;
import com.gabriel.marketplace.repository.AppUserRepository;
import com.gabriel.marketplace.repository.ExternalProductRepository;
import com.gabriel.marketplace.repository.StoreProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StoreProductService {
    private final StoreProductRepository repository;
    private final AppUserRepository userRepository;
    private final ExternalProductRepository externalProductRepository;

    @Transactional(readOnly = true)
    public List<StoreProductResponse> findAll() {
        return repository.findAllByActiveTrueOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<StoreProductResponse> findAllIncludingInactive() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<StoreProductResponse> findBySeller(Long sellerId) {
        return repository.findAllBySellerId(sellerId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public StoreProductResponse findById(Long id, AppUser currentUser) {
        StoreProduct product = getProduct(id);
        if (!product.getActive() && currentUser.getRole() != Role.ADMIN
                && !product.getSeller().getId().equals(currentUser.getId())) {
            throw new ResourceNotFoundException("Produto não encontrado: " + id);
        }
        return toResponse(product);
    }

    @Transactional
    public StoreProductResponse create(StoreProductRequest request, AppUser currentUser) {
        Long sellerId = currentUser.getRole() == Role.ADMIN ? request.sellerId() : currentUser.getId();
        StoreProduct product = StoreProduct.builder()
                .seller(getSeller(sellerId))
                .externalProduct(getExternalProduct(request.externalProductId()))
                .title(request.title().trim())
                .description(request.description())
                .imageUrl(request.imageUrl())
                .price(request.price())
                .stockQuantity(request.stockQuantity())
                .active(true)
                .build();
        return toResponse(repository.save(product));
    }

    @Transactional
    public StoreProductResponse update(Long id, StoreProductRequest request, AppUser currentUser) {
        StoreProduct product = getProduct(id);
        assertCanManage(product, currentUser);
        Long sellerId = currentUser.getRole() == Role.ADMIN ? request.sellerId() : product.getSeller().getId();
        product.update(request.title().trim(), request.description(), request.imageUrl(),
                request.price(), request.stockQuantity(), getSeller(sellerId),
                getExternalProduct(request.externalProductId()));
        return toResponse(product);
    }

    @Transactional
    public void deactivate(Long id, AppUser currentUser) {
        StoreProduct product = getProduct(id);
        assertCanManage(product, currentUser);
        product.deactivate();
    }

    private AppUser getSeller(Long id) {
        AppUser seller = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendedor não encontrado: " + id));
        if (!seller.isActive() || (seller.getRole() != Role.SELLER && seller.getRole() != Role.ADMIN)) {
            throw new IllegalArgumentException("O usuário informado não é um vendedor ativo.");
        }
        return seller;
    }

    private ExternalProduct getExternalProduct(Long id) {
        if (id == null) {
            return null;
        }
        return externalProductRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Referência externa não encontrada: " + id));
    }

    private StoreProduct getProduct(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado: " + id));
    }

    private void assertCanManage(StoreProduct product, AppUser currentUser) {
        if (currentUser.getRole() != Role.ADMIN
                && !product.getSeller().getId().equals(currentUser.getId())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Você só pode administrar os produtos da sua própria loja.");
        }
    }

    private StoreProductResponse toResponse(StoreProduct product) {
        ExternalProduct external = product.getExternalProduct();
        return new StoreProductResponse(product.getId(), product.getSeller().getId(),
                product.getSeller().getName(), external == null ? null : external.getId(),
                product.getTitle(), product.getDescription(), product.getImageUrl(),
                product.getPrice(), product.getStockQuantity(), product.getActive(),
                product.getCreatedAt(), product.getUpdatedAt());
    }
}
