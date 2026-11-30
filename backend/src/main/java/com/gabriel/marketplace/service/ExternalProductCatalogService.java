package com.gabriel.marketplace.service;

import com.gabriel.marketplace.dto.ExternalProductDTO.ExternalProductRequest;
import com.gabriel.marketplace.dto.ExternalProductDTO.ExternalProductResponse;
import com.gabriel.marketplace.entity.Category;
import com.gabriel.marketplace.entity.ExternalProduct;
import com.gabriel.marketplace.exception.DuplicateResourceException;
import com.gabriel.marketplace.exception.ResourceNotFoundException;
import com.gabriel.marketplace.repository.CategoryRepository;
import com.gabriel.marketplace.repository.ExternalProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExternalProductCatalogService {
    private final ExternalProductRepository repository;
    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public List<ExternalProductResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ExternalProductResponse findById(Long id) {
        return toResponse(getProduct(id));
    }

    @Transactional
    public ExternalProductResponse create(ExternalProductRequest request) {
        String provider = request.provider().trim();
        String externalId = request.externalProductId().trim();
        ensureUnique(provider, externalId, null);
        ExternalProduct product = ExternalProduct.builder()
                .provider(provider)
                .externalProductId(externalId)
                .title(request.title().trim())
                .description(request.description())
                .imageUrl(request.imageUrl())
                .sourcePrice(request.sourcePrice())
                .category(getCategory(request.categoryId()))
                .lastSyncedAt(OffsetDateTime.now())
                .build();
        return toResponse(repository.save(product));
    }

    @Transactional
    public ExternalProductResponse update(Long id, ExternalProductRequest request) {
        ExternalProduct product = getProduct(id);
        String provider = request.provider().trim();
        String externalId = request.externalProductId().trim();
        ensureUnique(provider, externalId, id);
        product.update(provider, externalId,
                request.title().trim(), request.description(), request.imageUrl(),
                request.sourcePrice(), getCategory(request.categoryId()));
        return toResponse(product);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getProduct(id));
    }

    private void ensureUnique(String provider, String externalId, Long ignoredId) {
        repository.findFirstByProviderIgnoreCaseAndExternalProductIdIgnoreCase(provider, externalId)
                .filter(existing -> !existing.getId().equals(ignoredId))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Este produto já está cadastrado para o provedor.");
                });
    }

    private Category getCategory(Long categoryId) {
        if (categoryId == null) {
            return null;
        }
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada: " + categoryId));
    }

    private ExternalProduct getProduct(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto externo não encontrado: " + id));
    }

    private ExternalProductResponse toResponse(ExternalProduct product) {
        Category category = product.getCategory();
        return new ExternalProductResponse(product.getId(), product.getProvider(),
                product.getExternalProductId(), product.getTitle(), product.getDescription(),
                product.getImageUrl(), product.getSourcePrice(),
                category == null ? null : category.getId(),
                category == null ? null : category.getName(),
                product.getLastSyncedAt(), product.getCreatedAt());
    }
}
