package org.yearup.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;
import org.yearup.models.Product;

import java.math.BigDecimal;
import java.util.List;
import jakarta.persistence.EntityManager;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Sql(scripts = "classpath:test-insert-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class ProductRepositoryTest {
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    public void getById_shouldReturn_theCorrectProduct() {
        // arrange
        int productId = entityManager.createQuery(
                        "select p.productId from Product p where p.name = :name", Integer.class)
                .setParameter("name", "Smartphone")
                .getSingleResult();

        // act
        Product actual = productRepository.findById(productId).orElse(null);

        // assert
        assertNotNull(actual, "Because product 1 should exist in the test database.");
        assertEquals(new BigDecimal("499.99"), actual.getPrice(), "Because I tried to get product 1 from the database.");
    }

    @Test
    void getById_shouldReturnEmpty_whenProductNotFound() {

        int productId = 999999;
        var actual = productRepository.findById(productId);
        assertTrue(actual.isEmpty());
    }

    @Test
    void findByCategoryId_shouldReturnCorrectProducts() {
        int categoryId = 1;
        List<Product> actual =
                productRepository.findByCategoryId(categoryId);
        assertFalse(actual.isEmpty());

        for (Product product : actual) {
            assertEquals(categoryId, product.getCategoryId());
        }
    }
    @Test
    void save_shouldCreateNewProduct() {
        Product product = new Product();

        product.setName("Test Keyboard");
        product.setPrice(new BigDecimal("49.99"));
        product.setCategoryId(1);
        product.setDescription("Repository test product");
        product.setStock(20);
        product.setFeatured(false);
        product.setSubCategory("Black");
        product.setImageUrl("keyboard.jpg");

        Product saved = productRepository.saveAndFlush(product);
        int productId = saved.getProductId();
        entityManager.clear();
        Product actual = productRepository
                .findById(productId).orElseThrow();

        assertTrue(productId > 0);
        assertEquals("Test Keyboard", actual.getName());
        assertEquals(new BigDecimal("49.99"), actual.getPrice());
        assertEquals(20, actual.getStock());
    }
    @Test
    void update_shouldSaveUpdatedProductFields() {
        Product product = productRepository.findAll()
                .stream()
                .findFirst()
                .orElseThrow();

        int productId = product.getProductId();
        product.setName("Updated Smartphone");
        product.setPrice(new BigDecimal("599.99"));
        product.setStock(100);

        productRepository.saveAndFlush(product);
        entityManager.clear();
        Product actual = productRepository.findById(productId).orElseThrow();

        assertEquals("Updated Smartphone", actual.getName());
        assertEquals(new BigDecimal("599.99"), actual.getPrice());
        assertEquals(100, actual.getStock());
    }

}
