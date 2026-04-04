package com.clothes.catalogue.service.impl;

import com.clothes.catalogue.model.Product;
import com.clothes.catalogue.repository.ProductRepository;
import com.clothes.catalogue.service.general.CategoryService;
import com.clothes.catalogue.service.general.ProductsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;


@Service
public class ProductsServiceImpl implements ProductsService {

    private static final Logger log = LoggerFactory.getLogger(ProductsServiceImpl.class);
    private final ProductRepository productRepository;
    private final CategoryService categoryService;

    public ProductsServiceImpl(ProductRepository productRepository, CategoryService categoryService) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
    }


    @Override
    public Iterable<Product> findAllProducts(String filter) {
        if (filter != null && !filter.isBlank()) {
            log.info("Searching for product with title: {}", filter);
            return this.productRepository.findAllByTitleLikeIgnoreCase("%" + filter + "%");
        } else {
            log.info("Searching for all products because there is no filter");
            return this.productRepository.findAll();
        }
    }

    @Override
    public Iterable<Product> findAllProducts(String productFilter, Integer categoryFilter) {
        String titleFilter = (productFilter != null && !productFilter.isBlank())
                ? "%" + productFilter + "%"
                : null;

        if (categoryFilter == null) {
            return this.
                    productRepository.findFiltered(titleFilter, null);
        }

        List<Integer> categoryIds = this.categoryService.getCategoryAndChildrenIds(categoryFilter);
        if (categoryIds.isEmpty()) {
            return Collections.emptyList();
        }

        return this.productRepository.findFilteredByCategories(titleFilter, categoryIds);
    }


    @Override
    public Product createProduct(String title, String description) {
        log.info("Product with title {} has been created", title);
        return this.productRepository.save(new Product(null, title, description, null));
    }
}
