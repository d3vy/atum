package com.clothes.manager.client.impl;

import com.clothes.manager.client.general.ProductsClient;
import com.clothes.manager.controller.payload.NewProductPayload;
import com.clothes.manager.dto.Category;
import com.clothes.manager.dto.Product;
import com.clothes.manager.exception.error.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Optional;


public class ProductsClientImpl implements ProductsClient {

    private static final Logger log = LoggerFactory.getLogger(ProductsClientImpl.class);

    private final RestClient restClient;

    public ProductsClientImpl(RestClient restClient) {
        this.restClient = restClient;
    }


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
                .body(new ParameterizedTypeReference<>() {
                });
    }


    @Override
    public Product createProduct(String title, String description, Category category) {
        log.info("Creating a new product with title: {}", title);
        Integer categoryId = category != null ? category.id() : null;
        NewProductPayload payload = new NewProductPayload(title, description, categoryId);
        try {
            return this.restClient
                    .post()
                    .uri("/api/v1/catalogue/products")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(Product.class);
        } catch (HttpClientErrorException.BadRequest e) {
            log.warn("Catalogue rejected create product request: {}", e.getMessage());
            throw new BadRequestException(List.of(
                    "Description must be at least 10 characters (and title between 3 and 50 characters) per catalogue rules."));
        }
    }
}
