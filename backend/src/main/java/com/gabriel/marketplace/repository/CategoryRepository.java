package com.gabriel.marketplace.repository;

import com.gabriel.marketplace.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    boolean existsByNameIgnoreCase(String name);
    Optional<Category> findFirstByNameIgnoreCase(String name);
}
