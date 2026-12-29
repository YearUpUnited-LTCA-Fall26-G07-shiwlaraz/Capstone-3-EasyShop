package org.yearup.models;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ShoppingCartItemTest {
    @Test /// Verifies that getLineTotal() correctly calculates the price multiplied by quantity.
    void getLineTotal_without_discount() {
        ShoppingCartItem item = new ShoppingCartItem();
        Product product = new Product();
        product.setProductId(1);
        product.setPrice(new BigDecimal("25.00"));
        item.setProduct(product);
        item.setQuantity(3);

        BigDecimal total = item.getLineTotal();
        assertEquals(new BigDecimal("75.00"), total);


    }
    @Test /// Verifies with 100% discount getLineTotal returns 0.00.
    void getLineTotal_with_full_discount() {
        ShoppingCartItem item = new ShoppingCartItem();
        Product product = new Product();
        product.setProductId(1);
        product.setPrice(new BigDecimal("39.99"));

        item.setProduct(product);
        item.setQuantity(2);
        item.setDiscountPercent(new BigDecimal("1.00"));
        BigDecimal total = item.getLineTotal();
        assertEquals(new BigDecimal("0.00"), total);
    }

    @Test /// Verifies that getLineTotal() rounds the final price to two decimal places (.00).
    void getLineTotal_with_rounding() {
        ShoppingCartItem item = new ShoppingCartItem();
        Product product = new Product();
        product.setProductId(1);
        product.setPrice(new BigDecimal("19.99"));

        item.setProduct(product);
        item.setQuantity(3);
        item.setDiscountPercent(new BigDecimal("0.15"));

        BigDecimal total = item.getLineTotal();
        assertEquals(new BigDecimal("50.97"), total);
    }

    @Test /// Verifies that getLineTotal() applies a partial discount.
    void getLineTotal_with_discount() {
        ShoppingCartItem item = new ShoppingCartItem();
        Product product = new Product();
        product.setProductId(1);
        product.setPrice(new BigDecimal("40.00"));

        item.setProduct(product);
        item.setQuantity(3);
        item.setDiscountPercent(new BigDecimal("0.20"));

        BigDecimal total = item.getLineTotal();
        assertEquals(new BigDecimal("96.00"), total);
    }
}