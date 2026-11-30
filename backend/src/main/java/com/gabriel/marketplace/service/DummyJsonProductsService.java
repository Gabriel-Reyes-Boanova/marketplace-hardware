package com.gabriel.marketplace.service;

import com.gabriel.marketplace.dto.ExternalProductDTO.*;
import org.springframework.stereotype.Service;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class DummyJsonProductsService
        implements ApiRequestService<DummyJsonProductResponse, Integer> {

    private final RestClient restClient;

    public DummyJsonProductsService(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("https://dummyjson.com")
                .build();
    }

    @Override
    public List<DummyJsonProductResponse> findAll() {

        DummyJsonProductsResponse response = restClient.get()
                .uri("/products?limit=0")
                .retrieve()
                .body(DummyJsonProductsResponse.class);

        return verifyAndGetProducts(response);
    }

    public List<DummyJsonProductResponse> findByCategory(String category) {
        if (category == null || category.isBlank()) {
            return findAll();
        }
        DummyJsonProductsResponse response = restClient.get()
                .uri("/products/category/{category}?limit=0", category)
                .retrieve()
                .body(DummyJsonProductsResponse.class);
        return verifyAndGetProducts(response);
    }

    public List<String> findCategories() {
        List<String> categories = restClient.get()
                .uri("/products/category-list")
                .retrieve()
                .body(new ParameterizedTypeReference<List<String>>() {});
        if (categories == null) {
            throw new IllegalStateException("A API externa não retornou as categorias.");
        }
        return categories;
    }

    @Override
    public DummyJsonProductResponse findById(Integer id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "O ID deve ser maior que zero."
            );
        }

        DummyJsonProductResponse response = restClient.get()
                .uri("/products/{id}", id)
                .retrieve()
                .body(DummyJsonProductResponse.class);

        verifyDummyProductResponse(response);

        return response;
    }

    private void verifyDummyProductResponse(Object response) {
        if (response == null) {
            throw new IllegalStateException(
                    "A API externa retornou uma resposta vazia."
            );
        }
    }

    private List<DummyJsonProductResponse> verifyAndGetProducts(DummyJsonProductsResponse response) {
        verifyDummyProductResponse(response);
        if (response.products() == null) {
            throw new IllegalStateException("A API externa não retornou a lista de produtos.");
        }
        return response.products();
    }
}