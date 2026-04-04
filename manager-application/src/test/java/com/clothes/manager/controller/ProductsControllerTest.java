package com.clothes.manager.controller;

import com.clothes.manager.client.general.CategoriesClient;
import com.clothes.manager.client.general.ProductClient;
import com.clothes.manager.client.general.ProductsClient;
import com.clothes.manager.controller.extraFunctions.Functions;
import com.clothes.manager.controller.payload.NewProductPayload;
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
    ProductClient productClient;
    @Mock
    CategoriesClient categoriesClient;
    @Mock
    Functions functions;

    @InjectMocks
    ProductsController controller;

    @Test
    @DisplayName("createNewProduct: should create a product, assign category, and redirect to the product page")
    void createNewProduct_WithCategory_RedirectsToProductPage() {
        var payload = new NewProductPayload("Iphone 16", "Cool thing", 3);
        var model = new ConcurrentModel();
        BindingResult bindingResult = new BeanPropertyBindingResult(payload, "newProductPayload");

        Mockito.when(productsClient.createProduct("Iphone 16", "Cool thing", null))
                .thenReturn(new Product(1, "Iphone 16", "Cool thing", null));

        var result = this.controller.createNewProduct(payload, bindingResult, model);

        Assertions.assertEquals("redirect:/catalogue/products/1", result);

        Mockito.verify(this.productsClient).createProduct("Iphone 16", "Cool thing", null);
        Mockito.verify(this.productClient).assignProductToCategory(1, 3);
    }

    @Test
    @DisplayName("createNewProduct: without category redirects to assign page")
    void createNewProduct_WithoutCategory_RedirectsToAssign() {
        var payload = new NewProductPayload("Iphone 16", "Cool thing", null);
        var model = new ConcurrentModel();
        BindingResult bindingResult = new BeanPropertyBindingResult(payload, "newProductPayload");

        Mockito.when(productsClient.createProduct("Iphone 16", "Cool thing", null))
                .thenReturn(new Product(1, "Iphone 16", "Cool thing", null));

        var result = this.controller.createNewProduct(payload, bindingResult, model);

        Assertions.assertEquals("redirect:/catalogue/products/1/assign_product_to_category", result);

        Mockito.verify(this.productsClient).createProduct("Iphone 16", "Cool thing", null);
        Mockito.verifyNoInteractions(this.productClient);
    }

    @Test
    @DisplayName("createNewProduct: should return the new product page with errors")
    void createNewProduct_RequestIsInvalid_ReturnsNewProductPageButWithErrors() {
        var payload = new NewProductPayload(" ", null, 1);
        var model = new ConcurrentModel();
        BindingResult bindingResult = new BeanPropertyBindingResult(payload, "newProductPayload");

        Mockito.doThrow(new BadRequestException(List.of("error 1", "error 2")))
                .when(this.productsClient)
                .createProduct(" ", null, null);

        Mockito.when(categoriesClient.getAllCategories("")).thenReturn(List.of());

        var result = this.controller.createNewProduct(payload, bindingResult, model);

        Assertions.assertEquals("catalogue/products/create_new_product", result);
        Assertions.assertEquals(payload, model.getAttribute("payload"));
        Assertions.assertEquals(List.of("error 1", "error 2"), model.getAttribute("errors"));

        Mockito.verify(this.productsClient).createProduct(" ", null, null);
        Mockito.verifyNoMoreInteractions(this.productsClient);
    }
}
