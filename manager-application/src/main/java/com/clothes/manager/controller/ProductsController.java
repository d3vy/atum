package com.clothes.manager.controller;

import com.clothes.manager.client.general.CategoriesClient;
import com.clothes.manager.client.general.CategoryClient;
import com.clothes.manager.client.general.ProductsClient;
import com.clothes.manager.controller.extraFunctions.Functions;
import com.clothes.manager.controller.payload.NewProductPayload;
import com.clothes.manager.dto.Category;
import com.clothes.manager.dto.Product;
import com.clothes.manager.exception.error.BadRequestException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Controller
@RequestMapping("catalogue/products")
public class ProductsController {

    private final ProductsClient productClient;
    private final CategoriesClient categoriesClient;
    private final CategoryClient categoryClient;
    private final Functions functions;

    public ProductsController(
            ProductsClient productClient,
            CategoriesClient categoriesClient,
            CategoryClient categoryClient,
            Functions functions) {
        this.productClient = productClient;
        this.categoriesClient = categoriesClient;
        this.categoryClient = categoryClient;
        this.functions = functions;
    }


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
        model.addAttribute("activeNav", "products");

        return "catalogue/products/list";
    }

    @GetMapping("create_new_product")
    public String getNewProductPage(Model model) {
        model.addAttribute("activeNav", "products");
        return "catalogue/products/create_new_product";
    }


    @PostMapping("create_new_product")
    public String createNewProduct(
            @ModelAttribute NewProductPayload payload,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("categories", categoriesClient.getAllCategories(""));
            model.addAttribute("payload", payload);
            model.addAttribute("activeNav", "products");
            return "catalogue/products/create_new_product";
        }

        try {
            Category category = null;
            if (payload.categoryId() != null) {
                category = this.categoryClient.findCategoryById(payload.categoryId());
            } else {
                model.addAttribute("categories", this.categoriesClient.getAllCategories(""));
                model.addAttribute("payload", payload);
                model.addAttribute("errors", List.of("Category is required"));
                model.addAttribute("activeNav", "products");
                return "catalogue/products/create_new_product";
            }

            Product product = this.productClient.createProduct(
                    payload.title(),
                    payload.description(),
                    category
            );

            return "redirect:/catalogue/products/%d".formatted(product.id());

        } catch (BadRequestException exception) {
            model.addAttribute("categories", this.categoriesClient.getAllCategories(""));
            model.addAttribute("payload", payload);
            model.addAttribute("errors", exception.getErrors());
            model.addAttribute("activeNav", "products");
            return "catalogue/products/create_new_product";
        }
    }


}
