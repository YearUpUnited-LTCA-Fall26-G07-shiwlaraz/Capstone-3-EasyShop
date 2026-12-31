package org.yearup.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.yearup.models.Order;
import org.yearup.models.User;
import org.yearup.service.OrderService;
import org.yearup.service.UserService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;
import java.security.Principal;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class OrderControllerTest {

    private MockMvc mockMvc;
    private OrderService orderService;
    private UserService userService;
    private Principal principal;

    @BeforeEach
    void setUp() {
        orderService = mock(OrderService.class);
        userService = mock(UserService.class);

        OrderController controller = new OrderController(orderService, userService);

        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        principal = () -> "testuser";
        User user = mock(User.class);
        when(user.getId()).thenReturn(1);
        when(userService.getByUserName("testuser")).thenReturn(user);
    }

    @Test
    void checkOut_success() throws Exception {
        Order order = new Order();
        order.setOrderId(10);
        order.setUserId(1);

        when(orderService.checkOut(1)).thenReturn(order);
        mockMvc.perform(post("/orders").principal(principal)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderId").value(10))
                .andExpect(jsonPath("$.userId").value(1));
        verify(orderService).checkOut(1);
    }
    @Test
    void checkOut_emptyCart() throws Exception {
        when(orderService.checkOut(1)).thenThrow(new ResponseStatusException(
                        BAD_REQUEST, "Cart is empty"));
        mockMvc.perform(post("/orders").principal(principal))
                .andExpect(status().isBadRequest());
        verify(orderService).checkOut(1);
    }
    @Test
    void checkOut_profileNotFound() throws Exception {
        when(orderService.checkOut(1)).thenThrow(new ResponseStatusException(
                        NOT_FOUND, "Profile not found"));
        mockMvc.perform(post("/orders").principal(principal))
                .andExpect(status().isNotFound());
        verify(orderService).checkOut(1);
    }
}