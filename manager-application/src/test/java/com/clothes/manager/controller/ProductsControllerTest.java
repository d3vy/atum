package com.clothes.manager.controller;

import com.clothes.manager.client.general.CategoriesClient;
import com.clothes.manager.client.general.CategoryClient;
import com.clothes.manager.client.general.ProductsClient;
import com.clothes.manager.controller.extraFunctions.Functions;
import com.clothes.manager.controller.payload.NewProductPayload;
import com.clothes.manager.dto.Category;
import com.clothes.manager.dto.Product;
import com.clothes.manager.exception.error.BadRequestException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ConcurrentModel;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;

import java.util.List;

@ExtendWith(MockitoExtension.class)
class ProductsControllerTest {

    @Mock
    ProductsClient productsClient;
    @Mock
    CategoriesClient categoriesClient;
    @Mock
    CategoryClient categoryClient;
    @Mock
    Functions functions;

    @InjectMocks
    ProductsController controller;

    @Test
    @DisplayName("createNewProduct: should create a product and redirect to the product page")
    void createNewProduct_RequestIsValid_RedirectsToProductPage() {
        var payload = new NewProductPayload("Iphone 16", "Cool thing", 3);
        var model = new ConcurrentModel();
        BindingResult bindingResult = new BeanPropertyBindingResult(payload, "newProductPayload");

        var category = new Category(3, "Phones", null, List.of());
        Mockito.when(categoryClient.findCategoryById(3)).thenReturn(category);
        Mockito.when(productsClient.createProduct("Iphone 16", "Cool thing", category))
                .thenReturn(new Product(1, "Iphone 16", "Cool thing", category));

        var result = this.controller.createNewProduct(payload, bindingResult, model);

        Assertions.assertEquals("redirect:/catalogue/products/1", result);

        Mockito.verify(this.categoryClient).findCategoryById(3);
        Mockito.verify(this.productsClient).createProduct("Iphone 16", "Cool thing", category);
        Mockito.verifyNoMoreInteractions(this.productsClient);
    }

    @Test
    @DisplayName("createNewProduct: should return the new product page with errors")
    void createNewProduct_RequestIsInvalid_ReturnsNewProductPageButWithErrors() {
        var payload = new NewProductPayload(" ", null, 1);
        var model = new ConcurrentModel();
        BindingResult bindingResult = new BeanPropertyBindingResult(payload, "newProductPayload");

        var category = new Category(1, "Cat", null, List.of());
        Mockito.when(categoryClient.findCategoryById(1)).thenReturn(category);
        Mockito.doThrow(new BadRequestException(List.of("error 1", "error 2")))
                .when(this.productsClient)
                .createProduct(" ", null, category);

        Mockito.when(categoriesClient.getAllCategories("")).thenReturn(List.of());

        var result = this.controller.createNewProduct(payload, bindingResult, model);

        Assertions.assertEquals("catalogue/products/create_new_product", result);
        Assertions.assertEquals(payload, model.getAttribute("payload"));
        Assertions.assertEquals(List.of("error 1", "error 2"), model.getAttribute("errors"));

        Mockito.verify(this.productsClient).createProduct(" ", null, category);
        Mockito.verifyNoMoreInteractions(this.productsClient);
    }
}
