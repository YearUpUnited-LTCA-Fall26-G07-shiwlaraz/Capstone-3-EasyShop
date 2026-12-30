package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ProductRepository;
import org.yearup.repository.ShoppingCartRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringJUnitConfig(ShoppingCartService.class)
class ShoppingCartServiceTest {

    @MockitoBean
    private ShoppingCartRepository shoppingCartRepository;

    @Autowired
    private ShoppingCartService shoppingCartService;

    @MockitoBean
    private ProductRepository productRepository;

    @MockitoBean
    private ProductService productService;

    @Test
    void getByUserId() {
        int userId = 1;
        CartItem cart = new CartItem();
        cart.setUserId(userId);
        cart.setQuantity(1);
        cart.setProductId(1);

        Product product = new Product();
        product.setProductId(1);
        product.setPrice(new BigDecimal("100.00"));
        product.setName("Laptop");

        when(shoppingCartRepository.findByUserId(userId)).thenReturn(List.of(cart));
        when(productRepository.findById(1)).thenReturn(Optional.of(product));
        ShoppingCart actual = shoppingCartService.getByUserId(userId);

        assertEquals(1, actual.getItems().size());
        ShoppingCartItem actualItem = actual.getItems().get(1);

        assertNotNull(actualItem);
        assertEquals(1, actualItem.getQuantity());
        assertEquals(product, actualItem.getProduct());
        assertEquals(0, new BigDecimal("100.00").compareTo(actual.getTotal()));

        verify(shoppingCartRepository).findByUserId(userId);
        verify(productRepository).findById(1);

    }
    @Test
    void userById_emptyCart() {
        int userId = 1;
        when(shoppingCartRepository.findByUserId(userId)).thenReturn(List.of());
        ShoppingCart actual = shoppingCartService.getByUserId(userId);
        assertEquals(0, actual.getItems().size());
        assertEquals(0, BigDecimal.ZERO.compareTo(actual.getTotal()));
        assertTrue(actual.getItems().isEmpty());
        verify(shoppingCartRepository).findByUserId(userId);

        verifyNoInteractions(productRepository);
    }
    @Test
    void addNewProduct() {
        int userId = 1;
        Product product = new Product();
        product.setProductId(1);
        product.setPrice(new BigDecimal("100.00"));
        product.setName("Laptop");


        CartItem newItem = new CartItem();
        newItem.setUserId(userId);
        newItem.setProductId(1);
        newItem.setQuantity(1);

        when(shoppingCartRepository.findByUserId(userId)).thenReturn(List.of()).thenReturn(
                List.of(newItem));
        when(productRepository.findById(1)).thenReturn(Optional.of(product));
        ShoppingCart actual = shoppingCartService.addProduct(userId, 1);

        ShoppingCartItem actualItem = actual.getItems().get(1);

        assertEquals(1, actual.getItems().size());
        assertNotNull(actual.getItems().get(1));
        assertEquals(product.getName(), actualItem.getProduct().getName());
        assertEquals(product.getProductId(), actualItem.getProduct().getProductId());
        assertEquals(product.getPrice(), actualItem.getProduct().getPrice());
    }
    @Test
    void addNewProduct_existingProduct() {
        int userId = 1;
        Product product = new Product();
        product.setProductId(1);
        product.setPrice(new BigDecimal("100.00"));
        product.setName("Laptop");


        CartItem items = new CartItem();
        items.setUserId(userId);
        items.setProductId(1);
        items.setQuantity(1);

        when(shoppingCartRepository.findByUserId(userId)).thenReturn(List.of(items));
        when(productRepository.findById(1)).thenReturn(Optional.of(product));

        ShoppingCart actual = shoppingCartService.addProduct(userId, 1);

        assertEquals(1, actual.getItems().size());
        assertEquals("Laptop", actual.getItems().get(1).getProduct().getName());
        assertEquals(new BigDecimal("100.00"), actual.getItems().get(1).getProduct().getPrice());
        assertEquals(new BigDecimal("200.00"), actual.getTotal());
        assertEquals(2, actual.getItems().get(1).getQuantity());

        verify(shoppingCartRepository, times(2)).findByUserId(userId);
        verify(shoppingCartRepository).save(items);
        verify(productRepository).findById(1);

    }
    @Test
    void updateQuantity() {
        int userId = 1;
        int productId = 1;
        int newQuantity = 5;
        Product product = new Product();
        product.setProductId(1);
        product.setPrice(new BigDecimal("100.00"));
        product.setName("Laptop");

        CartItem items = new CartItem();
        items.setUserId(userId);
        items.setProductId(productId);
        items.setQuantity(1);

        when(shoppingCartRepository.findByUserId(userId)).thenReturn(List.of(items));
        when(productRepository.findById(1)).thenReturn(Optional.of(product));
        ShoppingCart actual = shoppingCartService.updateQuantity(userId, productId, newQuantity);

        assertEquals(1, actual.getItems().size());
        assertEquals(newQuantity, actual.getItems().get(1).getQuantity());
        assertEquals(0, new BigDecimal("500.00").compareTo(actual.getTotal()));
        verify(productRepository).findById(1);
        verify(shoppingCartRepository).save(items);

    }
    @Test
    void clearCart() {
        int userId = 1;

        CartItem cartItem = new CartItem();
        cartItem.setUserId(userId);
        cartItem.setProductId(1);
        cartItem.setQuantity(1);

        when(shoppingCartRepository.findByUserId(userId)).thenReturn(List.of(cartItem)).thenReturn(List.of());
        ShoppingCart actual = shoppingCartService.clearCart(userId);

        assertEquals(0, actual.getItems().size());
        verify(shoppingCartRepository).deleteAll(List.of(cartItem));
        verify(shoppingCartRepository, times(2)).findByUserId(userId);
        verifyNoInteractions(productRepository);
    }
}