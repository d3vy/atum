package com.clothes.catalogue.service.general;

import com.clothes.catalogue.model.Product;

public interface ProductsService {
    Iterable<Product> findAllProducts(String productFilter);

    Iterable<Product> findAllProducts(String productFilter, Integer categoryFilter);

    Product createProduct(String title, String description);
}
