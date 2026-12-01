package com.gabriel.marketplace.service;

import com.gabriel.marketplace.dto.ExternalProductDTO.DummyJsonProductResponse;
import com.gabriel.marketplace.dto.ExternalProductDTO.PublishCatalogProductRequest;
import com.gabriel.marketplace.dto.StoreProductsDTO.StoreProductResponse;
import com.gabriel.marketplace.entity.AppUser;
import com.gabriel.marketplace.entity.*;
import com.gabriel.marketplace.exception.ResourceNotFoundException;
import com.gabriel.marketplace.repository.AppUserRepository;
import com.gabriel.marketplace.repository.CategoryRepository;
import com.gabriel.marketplace.repository.ExternalProductRepository;
import com.gabriel.marketplace.repository.StoreProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class CatalogPublishingService {
    private static final String PROVIDER = "DummyJSON";

    private final DummyJsonProductsService catalogService;
    private final AppUserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ExternalProductRepository externalProductRepository;
    private final StoreProductRepository storeProductRepository;

    @Transactional
    public StoreProductResponse publish(Integer catalogProductId, PublishCatalogProductRequest request,
                                        AppUser currentUser) {
        DummyJsonProductResponse source = catalogService.findById(catalogProductId);
        Long sellerId = currentUser.getRole() == Role.ADMIN ? request.sellerId() : currentUser.getId();
        AppUser seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendedor não encontrado: " + request.sellerId()));

        if (!seller.isActive() || (seller.getRole() != Role.SELLER && seller.getRole() != Role.ADMIN)) {
            throw new IllegalArgumentException("O usuário informado não é um vendedor ativo.");
        }

        String categoryName = source.category() == null || source.category().isBlank()
                ? "Outros"
                : source.category();
        Category category = categoryRepository.findFirstByNameIgnoreCase(categoryName)
                .orElseGet(() -> categoryRepository.save(Category.builder()
                        .name(categoryName)
                        .description("Categoria importada do catálogo DummyJSON.")
                        .build()));
        String imageUrl = source.images() != null && !source.images().isEmpty()
                ? source.images().get(0)
                : source.thumbnail();

        ExternalProduct reference = externalProductRepository
                .findFirstByProviderIgnoreCaseAndExternalProductIdIgnoreCase(PROVIDER, source.id().toString())
                .orElseGet(() -> externalProductRepository.save(ExternalProduct.builder()
                        .provider(PROVIDER)
                        .externalProductId(source.id().toString())
                        .title(source.title())
                        .description(source.description())
                        .imageUrl(imageUrl)
                        .sourcePrice(source.price())
                        .category(category)
                        .lastSyncedAt(OffsetDateTime.now())
                        .build()));

        reference.update(PROVIDER, source.id().toString(), source.title(), source.description(),
                imageUrl, source.price(), category);

        StoreProduct product = StoreProduct.builder()
                .seller(seller)
                .externalProduct(reference)
                .title(request.title().trim())
                .description(request.description())
                .imageUrl(request.imageUrl())
                .price(request.price())
                .stockQuantity(request.stockQuantity())
                .active(true)
                .build();

        StoreProduct saved = storeProductRepository.save(product);
        return new StoreProductResponse(saved.getId(), seller.getId(), seller.getName(),
                reference.getId(), saved.getTitle(), saved.getDescription(), saved.getImageUrl(),
                saved.getPrice(), saved.getStockQuantity(), saved.getActive(),
                saved.getCreatedAt(), saved.getUpdatedAt());
    }
}
