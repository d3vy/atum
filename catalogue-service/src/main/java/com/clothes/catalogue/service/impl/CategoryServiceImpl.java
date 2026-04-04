package com.clothes.catalogue.service.impl;

import com.clothes.catalogue.controller.payload.UpdateCategoryPayload;
import com.clothes.catalogue.model.Category;
import com.clothes.catalogue.repository.CategoryRepository;
import com.clothes.catalogue.service.general.CategoriesService;
import com.clothes.catalogue.service.general.CategoryService;
import com.clothes.catalogue.service.payload.CategoryResponse;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private static final Logger log = LoggerFactory.getLogger(CategoryServiceImpl.class);

    private final CategoryRepository categoryRepository;
    private final CategoriesService categoriesService;

    public CategoryServiceImpl(CategoryRepository categoryRepository, CategoriesService categoriesService) {
        this.categoryRepository = categoryRepository;
        this.categoriesService = categoriesService;
    }

    @Override
    public List<Integer> getCategoryAndChildrenIds(Integer categoryId) {
        return this.categoryRepository.findById(categoryId)
                .map(root -> {
                    List<Integer> result = new ArrayList<>();
                    collectIds(root, result);
                    return result;
                })
                .orElseGet(() -> {
                    log.warn("No category with id {}, product filter will match nothing", categoryId);
                    return Collections.emptyList();
                });
    }

    private void collectIds(Category category, List<Integer> ids) {
        ids.add(category.getId());
        for (Category child : category.getSubcategories()) {
            collectIds(child, ids);
        }
    }

    @Override
    public CategoryResponse getCategoryById(Integer id) {
        Category category = this.categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found"));
        return categoriesService.toResponse(category);
    }

    @Override
    public Category findCategoryById(Integer id) {
        return this.categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found"));
    }

    @Override
    public CategoryResponse updateCategory(Integer id, UpdateCategoryPayload payload) {

        Category category = this.categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found"));

        if (payload.title() != null && !payload.title().isBlank()) {
            category.setTitle(payload.title());
        }

        if (payload.parentId() != null) {
            if (!payload.parentId().equals(id)) { // Нельзя назначить категорию самой себе
                Category parent = this.categoryRepository.findById(payload.parentId())
                        .orElseThrow(() -> new EntityNotFoundException("Parent category not found"));
                category.setParent(parent);
            } else {
                throw new IllegalArgumentException("Cannot assign category to itself");
            }
        } else {
            category.setParent(null);
        }

        return categoriesService.toResponse(this.categoryRepository.save(category));
    }

    @Override
    public void deleteCategory(Integer id) {
        Category category = this.categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found"));

        if (!category.getSubcategories().isEmpty()) {
            category.getSubcategories()
                    .forEach(subcategory -> subcategory
                            .setParent(category.getParent())
                    );
        }

        this.categoryRepository.delete(category);
    }
}
