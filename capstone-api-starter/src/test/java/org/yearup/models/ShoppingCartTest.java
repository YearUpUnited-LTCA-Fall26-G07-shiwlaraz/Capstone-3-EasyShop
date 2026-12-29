package org.yearup.models;

import org.junit.jupiter.api.Test;
import org.springframework.objenesis.SpringObjenesis;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ShoppingCartTest {

    @Test /// Verifies that getTotal() correctly calculates the total price of a single product in the cart.
    void getTotal_single_product() {
        ShoppingCart cart = new ShoppingCart();
        Product product = new Product();
        product.setProductId(1);
        product.setPrice(new BigDecimal("50.00"));

        ShoppingCartItem item = new ShoppingCartItem();
        item.setProduct(product);
        item.setQuantity(2);
        cart.add(item);

        BigDecimal total = cart.getTotal();
        assertEquals(new BigDecimal("100.00"), total);

    }

    @Test /// Verifies that getTotal() correctly calculates the total price of multiple cart items.
    void getTotal_multiple_items()  {
        ShoppingCart cart = new ShoppingCart();
        Product product = new Product();
        product.setProductId(1);
        product.setPrice(new BigDecimal("50.00"));

        Product product2 = new Product();
        product2.setProductId(2);
        product2.setPrice(new BigDecimal("70.00"));

        Product product3 = new Product();
        product3.setProductId(3);
        product3.setPrice(new BigDecimal("49.99"));

        ShoppingCartItem cartItem = new ShoppingCartItem();
        cartItem.setProduct(product);
        cartItem.setQuantity(1);

        ShoppingCartItem cartItem2 = new ShoppingCartItem();
        cartItem2.setProduct(product2);
        cartItem2.setQuantity(1);

        ShoppingCartItem cartItem3 = new ShoppingCartItem();
        cartItem3.setProduct(product3);
        cartItem3.setQuantity(1);

        cart.add(cartItem);
        cart.add(cartItem2);
        cart.add(cartItem3);
        assertNotNull(product.getPrice(), "Product 1 price is null");
        assertNotNull(product2.getPrice(), "Product 2 price is null");
        assertNotNull(product3.getPrice(), "Product 3 price is null");

        BigDecimal total = cart.getTotal();
        assertEquals(new BigDecimal("169.99"), total);
    }

    @Test /// Verifies that getTotal() correctly calculates the cart total after applying a discount.
    void getTotal_with_discount() {
        ShoppingCart cart = new ShoppingCart();
        Product product = new Product();
        product.setProductId(1);
        product.setPrice(new BigDecimal("50.00"));

        ShoppingCartItem cartItem = new ShoppingCartItem();
        cartItem.setProduct(product);
        cartItem.setQuantity(2);
        cartItem.setDiscountPercent(new BigDecimal("0.10"));

        cart.add(cartItem);

        BigDecimal total = cart.getTotal();
        assertEquals(new BigDecimal("90.00"), total );
    }

    @Test /// Verifies that getTotal() returns zero when the shopping cart is empty.
    void getTotal_emptyCart() {
        ShoppingCart cart = new ShoppingCart();
        BigDecimal total = cart.getTotal();
        assertEquals(BigDecimal.ZERO, total);
    }



}