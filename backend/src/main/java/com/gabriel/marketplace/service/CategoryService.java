package com.gabriel.marketplace.service;

import com.gabriel.marketplace.dto.CategoryDTO.CategoryRequest;
import com.gabriel.marketplace.dto.CategoryDTO.CategoryResponse;
import com.gabriel.marketplace.entity.Category;
import com.gabriel.marketplace.exception.DuplicateResourceException;
import com.gabriel.marketplace.exception.ResourceNotFoundException;
import com.gabriel.marketplace.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository repository;

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse findById(Long id) {
        return toResponse(getCategory(id));
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        String name = request.name().trim();
        if (repository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Já existe uma categoria com esse nome.");
        }
        return toResponse(repository.save(Category.builder()
                .name(name)
                .description(request.description())
                .build()));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = getCategory(id);
        String name = request.name().trim();
        if (repository.existsByNameIgnoreCase(name)
                && !category.getName().equalsIgnoreCase(name)) {
            throw new DuplicateResourceException("Já existe uma categoria com esse nome.");
        }
        category.update(name, request.description());
        return toResponse(category);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getCategory(id));
    }

    private Category getCategory(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada: " + id));
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getDescription(),
                category.getCreatedAt(), category.getUpdatedAt());
    }
}
