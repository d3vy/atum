package com.clothes.manager.controller;

import com.clothes.manager.client.general.CategoriesClient;
import com.clothes.manager.client.general.ProductsClient;
import com.clothes.manager.controller.extraFunctions.Functions;
import com.clothes.manager.controller.payload.NewProductPayload;
import com.clothes.manager.dto.Product;
import com.clothes.manager.exception.error.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;


@Controller
@RequiredArgsConstructor
@RequestMapping("catalogue/products")
public class ProductsController {

    private final ProductsClient productClient;
    private final CategoriesClient categoriesClient;
    private final Functions functions;


    @GetMapping("list")
    public String getProductsList(
            Model model,
            @RequestParam(value = "productFilter", required = false) String productFilter,
            @RequestParam(value = "categoryFilter", required = false) Integer categoryFilter) {
        var categories = categoriesClient
                .getAllCategories("");
        List<Product> products;
        if (categoryFilter != null) {
            products = this.
                    productClient.findAllProductsByCategory(productFilter, categoryFilter);
        } else {
            products = this.
                    productClient.findAllProducts(productFilter);
        }

        model.addAttribute("products", products);
        model.addAttribute("categories", categories);
        model.addAttribute("productFilter", productFilter);
        model.addAttribute("categoryFilter", categoryFilter);

        return "catalogue/products/list";
    }

    @GetMapping("create_new_product")
    public String getNewProductPage() {
        return "catalogue/products/create_new_product";
    }


    @PostMapping("create_new_product")
    public String createNewProduct(NewProductPayload payload,
                                   Model model) {
        try {
            Product product =
                    this.productClient.createProduct(payload.title(), payload.description());
            return "redirect:/catalogue/products/%d".formatted(product.id());
        } catch (BadRequestException exception) {
            model.addAttribute("payload", payload);
            model.addAttribute("errors", exception.getErrors());
            return "catalogue/products/create_new_product";
        }
    }


}
