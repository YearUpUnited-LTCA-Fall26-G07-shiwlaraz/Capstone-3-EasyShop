package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Problem 2: @SpringBootTest caused JWT initialization errors.
// Fixed by using @SpringJUnitConfig to test ProductService separately
@SpringJUnitConfig(ProductService.class)
class ProductServiceTest {
    @Autowired
    private ProductService ProductService;

    @MockitoBean
    private ProductRepository ProductRepository;
    @Autowired
    private ProductService productService;

    @Test
    void productBySearchCategory() {
        Integer categoryId = 1;
        Product product = new Product();
        product.setProductId(1);
        product.setCategoryId(1);
        product.setPrice(new BigDecimal("499.99"));

        List<Product> productList = List.of(product);
        when(ProductRepository.findByCategoryId(categoryId)).thenReturn(productList);
        List<Product> actualProductList = ProductService.search(categoryId, null, null, null);

        assertEquals(1, actualProductList.size());
        assertEquals(productList, actualProductList);
        verify(ProductRepository).findByCategoryId(categoryId);
    }
    @Test
    void findAllProducts() {
        Product product1 = new Product();
        product1.setProductId(1);
        product1.setCategoryId(1);
        product1.setPrice(new BigDecimal("499.99"));

        Product product2 = new Product();
        product2.setProductId(2);
        product2.setCategoryId(1);
        product2.setPrice(new BigDecimal("299.99"));
        List<Product> productList = List.of(product1, product2);

        when(ProductRepository.findAll()).thenReturn(productList);
        List<Product> actualProductList = ProductService.search(null, null, null, null);

        assertEquals(2, actualProductList.size());
        assertEquals(productList, actualProductList);
        verify(ProductRepository).findAll();
    }

    @Test
    void searchByMinPrice() {
        Product product1 = new Product();
        product1.setProductId(1);
        product1.setCategoryId(1);
        product1.setPrice(new BigDecimal("499.99"));
        BigDecimal minPrice = new BigDecimal("300.00");

        Product product2 = new Product();
        product2.setProductId(2);
        product2.setCategoryId(1);
        product2.setPrice(new BigDecimal("299.99"));

        Product product3 = new Product();
        product3.setProductId(3);
        product3.setCategoryId(1);
        product3.setPrice(new BigDecimal("300.00"));

        List<Product> productList = List.of(product1, product2, product3);
        when(ProductRepository.findAll()).thenReturn(productList);
        List<Product> actaullist = productService.search(null,minPrice,
                null, null);

        assertEquals(2, actaullist.size());
        verify(ProductRepository).findAll();

    }
    @Test
    void searchByMaxPrice() {
        Product product1 = new Product();
        product1.setProductId(1);
        product1.setCategoryId(1);
        product1.setPrice(new BigDecimal("499.99"));
        Product product2 = new Product();
        product2.setProductId(2);
        product2.setCategoryId(1);
        product2.setPrice(new BigDecimal("299.99"));

        Product product3 = new Product();
        product3.setProductId(3);
        product3.setCategoryId(1);
        product3.setPrice(new BigDecimal("300.00"));

        BigDecimal maxPrice = new BigDecimal("300.00");

        List<Product> productList = List.of(product1, product2, product3);
        when(ProductRepository.findAll()).thenReturn(productList);
        List<Product> actaullist = productService.search(null,null,
                maxPrice, null);

        assertEquals(2, actaullist.size());
        verify(ProductRepository).findAll();

        List<Product> expectedList = List.of(product2, product3);
        assertEquals(expectedList, actaullist);
    }

    @Test
    void searchByMinPriceAndMaxPrice() {
        Product product1 = new Product();
        product1.setProductId(1);
        product1.setCategoryId(1);
        product1.setPrice(new BigDecimal("499.99"));
        Product product2 = new Product();
        product2.setProductId(2);
        product2.setCategoryId(1);
        product2.setPrice(new BigDecimal("299.99"));
        Product product3 = new Product();
        product3.setProductId(3);
        product3.setCategoryId(1);
        product3.setPrice(new BigDecimal("300.00"));

        Product product4 = new Product();
        product4.setProductId(4);
        product4.setCategoryId(1);
        product4.setPrice(new BigDecimal("100.00"));

        BigDecimal minPrice = new BigDecimal("299.99");
        BigDecimal maxPrice = new BigDecimal("300.00");

        List<Product> productList = List.of(product1, product2, product3, product4);
        when(ProductRepository.findAll()).thenReturn(productList);
        List<Product> actualList = productService.search(null,minPrice, maxPrice, null );

        assertEquals(2, actualList.size());
        List<Product> expectedList = List.of(product2, product3);
        assertEquals(expectedList, actualList);
        verify(ProductRepository).findAll();
    }

    @Test
    void searchBySubCategory() {
        Product product1 = new Product();
        product1.setProductId(1);
        product1.setCategoryId(1);
        product1.setPrice(new BigDecimal("499.99"));
        product1.setSubCategory("black");

        Product product2 = new Product();
        product2.setProductId(2);
        product2.setCategoryId(1);
        product2.setPrice(new BigDecimal("299.99"));
        product2.setSubCategory("blue");

        Product product3 = new Product();
        product3.setProductId(3);
        product3.setCategoryId(1);
        product3.setPrice(new BigDecimal("300.00"));
        product3.setSubCategory("red");

        Product product4 = new Product();
        product4.setProductId(4);
        product4.setCategoryId(1);
        product4.setPrice(new BigDecimal("100.00"));
        product4.setSubCategory("green");

        String SubCategory = "black";
        List<Product> productList = List.of(product1, product2, product3, product4);
        when(ProductRepository.findAll()).thenReturn(productList);
        List<Product> actualList = productService.search(null,null,null,SubCategory);

        assertEquals(1, actualList.size());
        List<Product> expectedList = List.of(product1);
        assertEquals(expectedList, actualList);
        verify(ProductRepository).findAll();
    }
    @Test
    void searchBySubCategoryMinAndMaxPrice() {
        Product product1 = new Product();
        product1.setProductId(1);
        product1.setCategoryId(1);
        product1.setPrice(new BigDecimal("499.99"));
        product1.setSubCategory("black");

        Product product2 = new Product();
        product2.setProductId(2);
        product2.setCategoryId(1);
        product2.setPrice(new BigDecimal("399.99"));
        product2.setSubCategory("black");

        Product product3 = new Product();
        product3.setProductId(3);
        product3.setCategoryId(1);
        product3.setPrice(new BigDecimal("450.00"));
        product3.setSubCategory("red");

        Product product4 = new Product();
        product4.setProductId(4);
        product4.setCategoryId(1);
        product4.setPrice(new BigDecimal("199.00"));
        product4.setSubCategory("green");

        Product product5 = new Product();
        product5.setProductId(5);
        product5.setCategoryId(1);
        product5.setPrice(new BigDecimal("599.99"));
        product5.setSubCategory("black");

        Integer categoryId = 1;
        String subCategory = "black";
        BigDecimal maxPrice = new BigDecimal("499.99");
        BigDecimal minPrice = new BigDecimal("399.99");
        List<Product> productList = List.of(product1, product2, product3, product4, product5);

        when(ProductRepository.findByCategoryId(categoryId)).thenReturn(productList);
        List<Product> actualList = productService.search(categoryId,minPrice,maxPrice,subCategory);
        assertEquals(2, actualList.size());
        List<Product> expectedList = List.of(product1,product2);
        assertEquals( expectedList, actualList);
        verify(ProductRepository).findByCategoryId(categoryId);
    }
    @Test
    void getById() {
        Product product1 = new Product();
        product1.setProductId(1);
        product1.setCategoryId(1);
        product1.setPrice(new BigDecimal("499.99"));
        Integer productId = 1;
        when(ProductRepository.findById(productId)).thenReturn(Optional.of(product1));
        Product actual = productService.getById(productId);
        assertEquals(product1, actual);
        verify(ProductRepository).findById(productId);
    }
    @Test
    void getById_notFound() {
        Integer productId = 999;
        when(ProductRepository.findById(productId)).thenReturn(Optional.empty());
        Product actual = productService.getById(productId);
        assertNull(actual);
        verify(ProductRepository).findById(productId);
    }



}