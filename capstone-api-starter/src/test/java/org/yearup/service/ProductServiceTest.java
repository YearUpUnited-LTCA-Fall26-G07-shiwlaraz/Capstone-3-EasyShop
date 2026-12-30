package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// Problem 2: @SpringBootTest caused JWT initialization errors.
// Fixed by using @SpringJUnitConfig to test ProductService separately
@SpringJUnitConfig(ProductService.class)
class ProductServiceTest {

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
        List<Product> actualProductList = productService.search(categoryId, null, null, null);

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
        List<Product> actualProductList = productService.search(null, null, null, null);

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
        List<Product> actaulList = productService.search(null,minPrice,
                null, null);

        assertEquals(2, actaulList.size());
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
    @Test
    void createProduct(){
        Product product = new Product();
        product.setProductId(99);
        product.setPrice(new BigDecimal("2.99"));
        product.setName("Headphone");

        Product savedProduct = new Product();
        savedProduct.setProductId(1);
        savedProduct.setPrice(new BigDecimal("2.99"));
        savedProduct.setName("Headphone");

        when(ProductRepository.save(product)).thenReturn(savedProduct);
        Product createdProduct = productService.create(product);
        assertEquals(0,product.getProductId());
        assertEquals(1,createdProduct.getProductId());
    }
    @Test
    void updateProduct() {
        Product existingProduct = new Product();
        existingProduct.setProductId(1);
        existingProduct.setName("HeadPhone");
        existingProduct.setPrice(new BigDecimal("2.99"));
        existingProduct.setStock(10);
        existingProduct.setCategoryId(1);


        Product updatedProduct = new Product();
        updatedProduct.setName("HeadSets");
        updatedProduct.setPrice(new BigDecimal("5.99"));
        updatedProduct.setStock(25);
        updatedProduct.setCategoryId(1);

        when(ProductRepository.findById(existingProduct.getProductId())).thenReturn(Optional.of(existingProduct));
        when(ProductRepository.save(existingProduct)).thenReturn(existingProduct);

        Product productUpdate = productService.update(existingProduct.getProductId(), updatedProduct);
        assertEquals(1, existingProduct.getProductId());
        assertEquals(1, productUpdate.getProductId());
        String name = "HeadSets";
        BigDecimal price = new BigDecimal("5.99");
        int stock = 25;
        assertEquals(name,productUpdate.getName());
        assertEquals(price,productUpdate.getPrice());
        assertEquals(stock, productUpdate.getStock());

    }
    @Test
    void deleteProduct() {
        int productId = 1;
        productService.delete(productId);
        verify(ProductRepository).deleteById(productId);
    }
    @Test
    void updateProduct_notFound() {
        Product updatedProduct = new Product();
        updatedProduct.setProductId(999);
        updatedProduct.setName("Laptop");
        updatedProduct.setPrice(new BigDecimal("299.99"));
        updatedProduct.setStock(25);

        when(ProductRepository.findById(updatedProduct.getProductId())).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> productService.update(updatedProduct.getProductId(), updatedProduct));
        verify(ProductRepository).findById(updatedProduct.getProductId());
        verify(ProductRepository, never()).save(any());
    }

    @Test
    void listByCategoryId() {
        int categoryId = 1;
        Product product1 = new Product();
        product1.setProductId(1);
        product1.setName("Laptop");
        product1.setCategoryId(categoryId);
        product1.setPrice(new BigDecimal("999.99"));
        product1.setStock(10);
        Product product2 = new Product();
        product2.setProductId(2);
        product2.setName("Keyboard");
        product2.setCategoryId(categoryId);
        product2.setPrice(new BigDecimal("79.99"));
        product2.setStock(25);

        List<Product> productList = List.of(product1, product2);
        when(ProductRepository.findByCategoryId(categoryId)).thenReturn(productList);

        List<Product> actualList = productService.listByCategoryId(categoryId);

        assertEquals(2, actualList.size());
        assertEquals(productList, actualList);
        verify(ProductRepository).findByCategoryId(categoryId);
    }
}