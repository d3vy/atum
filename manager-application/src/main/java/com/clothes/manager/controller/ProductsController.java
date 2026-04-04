package com.clothes.manager.controller;

import com.clothes.manager.client.general.CategoriesClient;
import com.clothes.manager.client.general.ProductClient;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


@Controller
@RequestMapping("catalogue/products")
public class ProductsController {

    private final ProductsClient productsClient;
    private final ProductClient productClient;
    private final CategoriesClient categoriesClient;
    private final Functions functions;

    public ProductsController(
            ProductsClient productsClient,
            ProductClient productClient,
            CategoriesClient categoriesClient,
            Functions functions) {
        this.productsClient = productsClient;
        this.productClient = productClient;
        this.categoriesClient = categoriesClient;
        this.functions = functions;
    }


    @GetMapping("list")
    public String getProductsList(
            Model model,
            @RequestParam(value = "productFilter", required = false) String productFilter,
            @RequestParam(value = "categoryFilter", required = false) Integer categoryFilter) {
        List<Category> categories = this.categoriesClient.getAllCategories("").stream()
                .filter(c -> c.parentId() == null)
                .collect(Collectors.toList());
        List<Product> products;
        if (categoryFilter != null) {
            products = this.productsClient.findAllProductsByCategory(productFilter, categoryFilter);
        } else {
            products = this.productsClient.findAllProducts(productFilter);
        }

        model.addAttribute("products", products);
        model.addAttribute("categories", categories);
        model.addAttribute("productFilter", productFilter);
        model.addAttribute("categoryFilter", categoryFilter);
        model.addAttribute(
                "categoryExpandIdsJson",
                categoryFilter == null
                        ? "[]"
                        : ancestorIdsJsonForSidebar(categories, categoryFilter));
        model.addAttribute("activeNav", "products");

        return "catalogue/products/list";
    }

    /**
     * IDs of categories that must be expanded in the sidebar so the active {@code categoryFilter} is visible
     * (all nodes on the path from root to the selected category, excluding the leaf).
     */
    private static String ancestorIdsJsonForSidebar(List<Category> roots, int categoryFilter) {
        List<Integer> path = new ArrayList<>();
        if (!findCategoryPath(roots, categoryFilter, path) || path.size() <= 1) {
            return "[]";
        }
        return path.subList(0, path.size() - 1).stream()
                .map(String::valueOf)
                .collect(Collectors.joining(",", "[", "]"));
    }

    private static boolean findCategoryPath(List<Category> nodes, int targetId, List<Integer> path) {
        if (nodes == null) {
            return false;
        }
        for (Category c : nodes) {
            if (Objects.equals(c.id(), targetId)) {
                path.add(c.id());
                return true;
            }
            List<Category> subs = c.subcategories();
            if (subs != null && !subs.isEmpty()) {
                path.add(c.id());
                if (findCategoryPath(subs, targetId, path)) {
                    return true;
                }
                path.remove(path.size() - 1);
            }
        }
        return false;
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
            model.addAttribute("categories", this.categoriesClient.getAllCategories(""));
            model.addAttribute("payload", payload);
            model.addAttribute("activeNav", "products");
            return "catalogue/products/create_new_product";
        }

        try {
            Product product = this.productsClient.createProduct(
                    payload.title(),
                    payload.description(),
                    null
            );

            if (payload.categoryId() != null) {
                this.productClient.assignProductToCategory(product.id(), payload.categoryId());
                return "redirect:/catalogue/products/%d".formatted(product.id());
            }

            return "redirect:/catalogue/products/%d/assign_product_to_category".formatted(product.id());

        } catch (BadRequestException exception) {
            model.addAttribute("categories", this.categoriesClient.getAllCategories(""));
            model.addAttribute("payload", payload);
            model.addAttribute("errors", exception.getErrors());
            model.addAttribute("activeNav", "products");
            return "catalogue/products/create_new_product";
        }
    }


}
