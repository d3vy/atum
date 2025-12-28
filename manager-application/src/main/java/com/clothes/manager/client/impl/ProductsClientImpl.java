package com.clothes.manager.client.impl;

import com.clothes.manager.client.general.ProductsClient;
import com.clothes.manager.controller.payload.NewProductPayload;
import com.clothes.manager.dto.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Optional;


@Slf4j
@RequiredArgsConstructor
public class ProductsClientImpl implements ProductsClient {

    private final RestClient restClient;


    @Override
    public List<Product> findAllProducts(String filter) {
        log.info("Fetching all products with filter: {}", filter);
        return this.restClient
                .get()
                .uri("/api/v1/catalogue/products?productFilter={filter}", filter)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
    }

    @Override
    public List<Product> findAllProductsByCategory(String productFilter, Integer categoryFilter) {
        log.info("Fetching products with productFilter: '{}' and categoryFilter: {}", productFilter, categoryFilter);

        String uri = UriComponentsBuilder
                .fromPath("/api/v1/catalogue/products")
                .queryParamIfPresent("productFilter",
                        Optional.ofNullable(productFilter).filter(f -> !f.isBlank()))
                .queryParamIfPresent("categoryFilter",
                        Optional.ofNullable(categoryFilter))
                .build()
                .toUriString();

        return restClient
                .get()
                .uri(uri)
                .retrieve()
                .body(new ParameterizedTypeReference<List<Product>>() {});
    }


    @Override
    public Product createProduct(String title, String description) {
        log.info("Creating a new product with title: {}", title);
        NewProductPayload payload = new NewProductPayload(title, description);
        return this.restClient
                .post()
                .uri("/api/v1/catalogue/products")
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .body(Product.class);
    }
}
