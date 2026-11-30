package com.gabriel.marketplace.repository;

import com.gabriel.marketplace.entity.ExternalProduct;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ExternalProductRepository extends JpaRepository<ExternalProduct, Long> {
    boolean existsByProviderIgnoreCaseAndExternalProductIdIgnoreCase(String provider, String externalProductId);
    Optional<ExternalProduct> findFirstByProviderIgnoreCaseAndExternalProductIdIgnoreCase(
            String provider, String externalProductId);
}
