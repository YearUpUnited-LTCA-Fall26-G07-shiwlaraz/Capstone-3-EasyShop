package org.yearup.service;

import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ProductRepository;
import org.yearup.repository.ShoppingCartRepository;


import java.util.List;

@Service
public class ShoppingCartService
{
    // a shopping cart is built from cart rows plus a product lookup for each row
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;
    private final ProductRepository productRepository;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService,
                               ProductRepository productRepository)
    {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
        this.productRepository = productRepository;
    }

    public ShoppingCart getByUserId(int userId)
    {
        // load the user's cart rows, look up each product, and build the ShoppingCart
        List<CartItem> cartRows = shoppingCartRepository.findByUserId(userId);
        ShoppingCart cart = new ShoppingCart();

        for (CartItem row : cartRows) {
            Product product = productRepository.findById(row.getProductId())
                    .orElseThrow();
            ShoppingCartItem item = new ShoppingCartItem();
            item.setProduct(product);
            item.setQuantity(row.getQuantity());

            cart.add(item);
        }
        return cart;
    }

    // add additional methods here
    public ShoppingCart addProduct(int userId, int productId) {
        List<CartItem> cartRows = shoppingCartRepository.findByUserId(userId);
        for (CartItem row : cartRows) {
            if (row.getProductId() == productId) {
                row.setQuantity(row.getQuantity() + 1);

                shoppingCartRepository.save(row);
                return getByUserId(userId);
            }
        }
        CartItem newItem = new CartItem();
        newItem.setUserId(userId);
        newItem.setProductId(productId);
        newItem.setQuantity(1);
        shoppingCartRepository.save(newItem);
        return getByUserId(userId);

    }
    public ShoppingCart updateQuantity(int userId, int productId, int quantity) {
        if (quantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Quantity must be greater than zero");}
        List<CartItem> cartRows = shoppingCartRepository.findByUserId(userId);
        for (CartItem row : cartRows) {
            if (row.getProductId() == productId) {
                row.setQuantity(quantity);
                shoppingCartRepository.save(row);
                return getByUserId(userId);}
        }throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Product not found in shopping cart");
    }
    @Transactional
    public ShoppingCart clearCart(int userId) {
        List<CartItem> cartRows = shoppingCartRepository.findByUserId(userId);
        shoppingCartRepository.deleteAll(cartRows);
        return getByUserId(userId);
    }
}
