package com.demo.shop.controller;

import com.demo.shop.entity.Product;
import com.demo.shop.exception.ResourceNotFoundException;
import com.demo.shop.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private ProductService productService;

    @Test
    void listsProducts() throws Exception {
        Product p = new Product("SKU-1", "Widget", new BigDecimal("9.99"), 3, null);
        when(productService.findAll()).thenReturn(Collections.singletonList(p));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sku").value("SKU-1"))
                .andExpect(jsonPath("$[0].price").value(9.99));
    }

    @Test
    void returns404ForUnknownProduct() throws Exception {
        when(productService.findById(42L)).thenThrow(new ResourceNotFoundException("Product", 42L));

        mockMvc.perform(get("/api/products/42"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Product not found: 42"));
    }
}
