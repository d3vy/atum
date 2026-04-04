package com.clothes.manager.client.general;

import com.clothes.manager.dto.Category;
import com.clothes.manager.dto.Product;

import java.util.List;

public interface ProductsClient {

    List<Product> findAllProducts(String filter);
    List<Product> findAllProductsByCategory(String filter, Integer filterCategory);
    Product createProduct(String title, String description, Category category);

}
