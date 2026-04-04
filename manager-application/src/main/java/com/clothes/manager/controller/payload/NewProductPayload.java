package com.clothes.manager.controller.payload;

import com.clothes.manager.dto.Category;

public record NewProductPayload(String title, String description, Integer categoryId) {
}
