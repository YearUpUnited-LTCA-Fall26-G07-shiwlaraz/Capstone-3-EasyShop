package org.yearup.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.yearup.models.Product;
import org.yearup.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;
import java.math.BigDecimal;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProductControllerTest {
    private MockMvc mockMvc;
    private ProductService productService;
    private Product product;
    @BeforeEach
    void setUp() {
        productService = mock(ProductService.class);
        ProductsController controller = new ProductsController(productService);
        JsonMapper mapper = JsonMapper.builder()
                .disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
                .build();

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setMessageConverters(new JacksonJsonHttpMessageConverter(mapper))
                .build();

        product = new Product();
        product.setProductId(1);
        product.setName("Gaming Keyboard");
        product.setPrice(new BigDecimal("79.99"));
        product.setStock(35);
    }
    @Test
    void getAllProducts_success() throws Exception {
        when(productService.search(null, null, null, null))
                .thenReturn(List.of(product));
        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productId").value(1))
                .andExpect(jsonPath("$[0].name")
                        .value("Gaming Keyboard"));
        verify(productService).search(null, null, null, null);
    }
    @Test
    void searchProducts_withFilters() throws Exception {
        BigDecimal min = new BigDecimal("10");
        BigDecimal max = new BigDecimal("100");
        when(productService.search(1, min, max, "Black"))
                .thenReturn(List.of(product));
        mockMvc.perform(get("/products")
                        .param("cat", "1")
                        .param("minPrice", "10")
                        .param("maxPrice", "100")
                        .param("subCategory", "Black"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productId").value(1));
        verify(productService)
                .search(1, min, max, "Black");
    }
    @Test
    void getProductById_success() throws Exception {
        when(productService.getById(1)).thenReturn(product);
        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(1))
                .andExpect(jsonPath("$.name")
                        .value("Gaming Keyboard"));
        verify(productService).getById(1);
    }
    @Test
    void getProductById_notFound() throws Exception {
        when(productService.getById(9999)).thenThrow(new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Product not found"));
        mockMvc.perform(get("/products/9999")).andExpect(status().isNotFound());
        verify(productService).getById(9999);
    }
    @Test
    void createProduct_success() throws Exception {
        when(productService.create(any(Product.class))).thenReturn(product);
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Gaming Keyboard",
                                    "price": 79.99,
                                    "stock": 35,
                                    "categoryId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.productId").value(1));
        verify(productService).create(any(Product.class));
    }

    @Test
    void updateProduct_success() throws Exception {
        when(productService.getById(1)).thenReturn(product);
        product.setName("Updated Keyboard");
        product.setPrice(new BigDecimal("99.99"));
        product.setStock(100);
        when(productService.update(eq(1), any(Product.class))).thenReturn(product);
        mockMvc.perform(put("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Updated Keyboard",
                                    "price": 99.99,
                                    "stock": 100,
                                    "categoryId": 1
                                }
                                """))
                .andExpect(status().isOk());
        verify(productService).update(
                eq(1),
                argThat(p ->
                        "Updated Keyboard".equals(p.getName())
                                && p.getStock() == 100
                                && new BigDecimal("99.99")
                                .compareTo(p.getPrice()) == 0)
        );
    }
    @Test
    void deleteProduct_success() throws Exception {
        when(productService.getById(1)).thenReturn(product);
        mockMvc.perform(delete("/products/1")).andExpect(status().isNoContent());

        verify(productService).delete(1);
    }
}