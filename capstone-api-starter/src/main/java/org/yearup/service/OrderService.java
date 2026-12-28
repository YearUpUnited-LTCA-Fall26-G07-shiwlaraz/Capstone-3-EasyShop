package org.yearup.service;

import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.*;
import org.yearup.repository.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {
    public final OrderRepository orderRepository;
    public final OrderLineItemRepository orderLineItemRepository;
    public final ProductRepository productRepository;
    public final ShoppingCartRepository shoppingCartRepository;
    public final ProfileRepository profileRepository;


    public OrderService(OrderRepository orderRepository,
                        OrderLineItemRepository orderLineItemRepository,
                        ProductRepository productRepository,
                        ShoppingCartRepository shoppingCartRepository,
                        ProfileRepository profileRepository) {
        this.orderRepository = orderRepository;
        this.orderLineItemRepository = orderLineItemRepository;
        this.productRepository = productRepository;
        this.shoppingCartRepository = shoppingCartRepository;
        this.profileRepository = profileRepository;
    }
    @Transactional
    public Order checkOut(int userId) {
        List<CartItem> cartRows = shoppingCartRepository.findByUserId(userId);
        if (cartRows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cart is empty");
    }
        Profile profile = profileRepository.findById(userId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, " Profile not found"));
        Order order = new Order();
        order.setUserId(userId);
        order.setDate(LocalDateTime.now());
        order.setAddress(profile.getAddress());
        order.setCity(profile.getCity());
        order.setState(profile.getState());
        order.setZip(profile.getZip());
        order.setShippingAmount(BigDecimal.ZERO);
        Order savedOrder = orderRepository.save(order);

        int orderId = savedOrder.getOrderId();
        for (CartItem row: cartRows) {
            Product product = productRepository.findById(row.getProductId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, " Product not found"));
            OrderLineItem orderLineItem = new OrderLineItem();
            orderLineItem.setOrder_id(orderId);
            orderLineItem.setProduct_id(row.getProductId());
            orderLineItem.setQuantity(row.getQuantity());
            orderLineItem.setSalesPrice(product.getPrice());
            orderLineItem.setDiscount(BigDecimal.ZERO);

            orderLineItemRepository.save(orderLineItem);
        }
        shoppingCartRepository.deleteAll(cartRows);

        return savedOrder;
    }
}
