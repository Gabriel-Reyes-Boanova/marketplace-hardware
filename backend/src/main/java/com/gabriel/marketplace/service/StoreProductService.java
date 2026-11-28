package com.gabriel.marketplace.service;

import com.gabriel.marketplace.dto.StoreProductsDTO;
import com.gabriel.marketplace.entity.AppUser;
import com.gabriel.marketplace.entity.Category;
import com.gabriel.marketplace.entity.ExternalProduct;
import com.gabriel.marketplace.entity.StoreProduct;
import com.gabriel.marketplace.exception.CategoryNotFindException;
import com.gabriel.marketplace.exception.ProductNotFindException;
import com.gabriel.marketplace.exception.UserExistsException;
import com.gabriel.marketplace.repository.AppUserRepository;
import com.gabriel.marketplace.repository.CategoryRepository;
import com.gabriel.marketplace.repository.ExternalProductRepository;
import com.gabriel.marketplace.repository.StoreProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.gabriel.marketplace.dto.StoreProductsDTO.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StoreProductService {

    private final StoreProductRepository repository;
    private final CategoryRepository categoryRepository;
    private final AppUserRepository userRepository;

    public void deleteByTitle(String title) {
        if (!repository.existsByTitle(title)) {
            throw new ProductNotFindException("Produto com titulo " + title + " não foi achado.");
        }
        repository.deleteByTitle(title);
    }

    public List<StoreProductResponse> findAllProducts(){
        return repository.findAll().stream().map(this::convertResponse).toList();
    }

    public List<StoreProductResponse> findAllProductsByCategory(String categoryTile) {
        if(!repository.existsByCategory(categoryTile)){
            throw new CategoryNotFindException("A categoria " + categoryTile + " nao existe");
        }

        return repository.findByCategory(categoryTile)
                .stream()
                .map(this::convertResponse)
                .toList();
    }

    public StoreProductResponse findProductByTitle(String title){
        StoreProduct product = repository.findByTitle(title)
                .orElseThrow( () ->
                        new ProductNotFindException("Não existe produto com o titulo " + title));

        return convertResponse(product);
    }

    public StoreProductResponse createProduct(StoreProductRequest request){
        if(!categoryRepository.existsByTitle(request.category().getTitle())){
            throw new CategoryNotFindException("A categoria " + request.category().getTitle() + " não existe");
        }

        if(!userRepository.existsByEmail(request.seller().getEmail())){
            throw new UserExistsException("O usuario com o email " + request.seller().getEmail() + " não existe");
        }

        StoreProduct productSave = repository.save(convertResponse(request));

        return convertResponse(productSave);
    }

    private StoreProductResponse convertResponse(StoreProduct product) {
        return new StoreProductResponse(
                product.getId(),
                product.getTitle(),
                product.getDescription(),
                product.getCategory().getTitle(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getImageUrl(),
                product.getSeller().getName(),
                product.getSeller().getEmail(),
                product.getActive()
        );
    }

    private StoreProduct convertResponse(StoreProductRequest product){
        return StoreProduct.builder()
                .title(product.title())
                .description(product.description())
                .category(product.category())
                .price(product.price())
                .imageUrl(product.imageUrl())
                .seller(product.seller())
                .externalProduct(product.externalProduct())
                .stockQuantity(product.quantity())
                .build();
    }

}
