package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.*;
import org.yearup.repository.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringJUnitConfig(OrderService.class)
class OrderServiceTest {

    @MockitoBean
    private OrderRepository orderRepository;
    @MockitoBean
    private OrderLineItemRepository orderLineItemRepository;

    @MockitoBean
    private ProductRepository productRepository;
    @MockitoBean
    private ShoppingCartRepository shoppingCartRepository;

    @MockitoBean
    private ProfileRepository profileRepository;
    @Autowired
    private OrderService orderService;

    @Test
    void checkout_emptyCart() {
        int userId = 1;
        when(shoppingCartRepository.findByUserId(userId)).thenReturn(List.of());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> orderService.checkOut(userId));
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());


        verify(shoppingCartRepository).findByUserId(userId);
        verifyNoInteractions(orderRepository, orderLineItemRepository, productRepository,
                profileRepository);
        verify(shoppingCartRepository, never()).deleteAll(anyList());
    }

    @Test
    void checkout_profileNotFound() {
        int userId = 1;

        CartItem cartItem = new CartItem();
        cartItem.setUserId(userId);
        cartItem.setProductId(1);
        cartItem.setQuantity(2);

        when(shoppingCartRepository.findByUserId(userId)).thenReturn(List.of(cartItem));
        when(profileRepository.findById(userId)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> orderService.checkOut(userId));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(shoppingCartRepository).findByUserId(userId);
        verify(profileRepository).findById(userId);
        verifyNoInteractions(orderRepository, orderLineItemRepository, productRepository);
        verify(shoppingCartRepository, never()).deleteAll(anyList());
    }

    @Test
    void checkout_successful() {
        int userId = 1;
        int orderId = 100;

        Profile profile = new Profile();
        profile.setUserId(userId);
        profile.setFirstName("Test");
        profile.setLastName("User");
        profile.setAddress("123 Test Street");
        profile.setCity("Upper Darby");
        profile.setState("PA");
        profile.setZip("19082");

        Product product1 = new Product();
        product1.setProductId(1);
        product1.setName("Laptop");
        product1.setPrice(new BigDecimal("500.00"));

        Product product2 = new Product();
        product2.setProductId(2);
        product2.setName("Keyboard");
        product2.setPrice(new BigDecimal("50.00"));

        CartItem cartItem1 = new CartItem();
        cartItem1.setUserId(userId);
        cartItem1.setProductId(1);
        cartItem1.setQuantity(2);

        CartItem cartItem2 = new CartItem();
        cartItem2.setUserId(userId);
        cartItem2.setProductId(2);
        cartItem2.setQuantity(1);

        List<CartItem> cartRows = List.of(cartItem1, cartItem2);

        when(shoppingCartRepository.findByUserId(userId)).thenReturn(cartRows);
        when(profileRepository.findById(userId)).thenReturn(Optional.of(profile));
        when(productRepository.findById(1)).thenReturn(Optional.of(product1));
        when(productRepository.findById(2)).thenReturn(Optional.of(product2));

        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
                    Order order = invocation.getArgument(0);
                    order.setOrderId(orderId);
                    return order;});

        Order actual = orderService.checkOut(userId);

        assertNotNull(actual);
        assertEquals(orderId, actual.getOrderId());
        assertEquals(userId, actual.getUserId());
        assertNotNull(actual.getDate());
        assertEquals("123 Test Street", actual.getAddress());
        assertEquals("Upper Darby", actual.getCity());
        assertEquals("PA", actual.getState());
        assertEquals("19082", actual.getZip());
        assertEquals(BigDecimal.ZERO, actual.getShippingAmount());

        verify(shoppingCartRepository).findByUserId(userId);
        verify(profileRepository).findById(userId);
        verify(orderRepository).save(any(Order.class));
        verify(productRepository).findById(1);
        verify(productRepository).findById(2);

        ArgumentCaptor<OrderLineItem> captor = ArgumentCaptor.forClass(OrderLineItem.class);

        verify(orderLineItemRepository, times(2)).save(captor.capture());
        List<OrderLineItem> savedItems = captor.getAllValues();
        assertEquals(orderId, savedItems.get(0).getOrder_id());
        assertEquals(1, savedItems.get(0).getProduct_id());
        assertEquals(2, savedItems.get(0).getQuantity());
        assertEquals(new BigDecimal("500.00"), savedItems.get(0).getSalesPrice());
        assertEquals(BigDecimal.ZERO, savedItems.get(0).getDiscount());

        assertEquals(orderId, savedItems.get(1).getOrder_id());
        assertEquals(2, savedItems.get(1).getProduct_id());
        assertEquals(1, savedItems.get(1).getQuantity());
        assertEquals(new BigDecimal("50.00"), savedItems.get(1).getSalesPrice());
        assertEquals(BigDecimal.ZERO, savedItems.get(1).getDiscount());
        verify(shoppingCartRepository).deleteAll(cartRows);
    }
}