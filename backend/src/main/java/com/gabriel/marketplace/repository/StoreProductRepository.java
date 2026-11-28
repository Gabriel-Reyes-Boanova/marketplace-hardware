package com.gabriel.marketplace.repository;

import com.gabriel.marketplace.entity.StoreProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StoreProductRepository extends JpaRepository<StoreProduct, UUID> {
    List<StoreProduct> findByCategory(String categoryTitle);

    Optional<StoreProduct> findByTitle(String title);

    boolean existsByCategory(String categoryTitle);
    boolean existsByTitle(String title);
    void deleteByTitle(String title);
}
