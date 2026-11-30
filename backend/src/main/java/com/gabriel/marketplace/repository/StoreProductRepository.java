package com.gabriel.marketplace.repository;

import com.gabriel.marketplace.entity.StoreProduct;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StoreProductRepository extends JpaRepository<StoreProduct, Long> {
    List<StoreProduct> findAllByActiveTrueOrderByCreatedAtDesc();
    List<StoreProduct> findAllBySellerId(Long sellerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from StoreProduct p where p.id = :id")
    Optional<StoreProduct> findByIdForUpdate(@Param("id") Long id);
}
