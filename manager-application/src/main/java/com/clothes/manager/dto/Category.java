package com.clothes.manager.dto;

import java.util.List;

/**
 * Mirrors catalogue {@code CategoryResponse}: API sends {@code parentId}, not a nested parent object.
 */
public record Category(
        Integer id,
        String title,
        Integer parentId,
        List<Category> subcategories
) {
    public Category {
        subcategories = subcategories == null ? List.of() : subcategories;
    }
}
