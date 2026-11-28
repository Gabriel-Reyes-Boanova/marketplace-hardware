package com.gabriel.marketplace.dto;

import com.gabriel.marketplace.entity.AppUser;
import com.gabriel.marketplace.entity.Category;
import com.gabriel.marketplace.entity.ExternalProduct;

import java.math.BigDecimal;
import java.util.UUID;

public class StoreProductsDTO {

    private StoreProductsDTO(){}

    public record StoreProductRequest(
        String title,
        String description,
        Category category,
        BigDecimal price,
        String imageUrl,
        AppUser seller,
        ExternalProduct externalProduct,
        Integer quantity
    ){}

    public record StoreProductResponse(
        UUID id,
        String title,
        String description,
        String category,
        BigDecimal price,
        Integer quantity,
        String imageUrl,
        String sellerName,
        String sellerEmail,
        Boolean active
    ){}
}
