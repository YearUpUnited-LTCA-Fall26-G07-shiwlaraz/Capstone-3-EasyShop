package org.yearup.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.yearup.models.ShoppingCart;
import org.yearup.models.User;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;
import java.security.Principal;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ShoppingCartControllerTest {
    private MockMvc mockMvc;
    private ShoppingCartService shoppingCartService;
    private UserService userService;
    private Principal principal;

    @BeforeEach
    void setUp() {
        shoppingCartService = mock(ShoppingCartService.class);
        userService = mock(UserService.class);
        ShoppingCartController controller = new ShoppingCartController(
                        shoppingCartService, userService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        principal = () -> "testuser";
        User user = mock(User.class);
        when(user.getId()).thenReturn(1);
        when(userService.getByUserName("testuser")).thenReturn(user);
    }
    @Test
    void getCart_success() throws Exception {
        ShoppingCart cart = new ShoppingCart();
        when(shoppingCartService.getByUserId(1)).thenReturn(cart);
        mockMvc.perform(get("/cart").principal(principal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0));
        verify(shoppingCartService).getByUserId(1);
    }
    @Test
    void addProduct_success() throws Exception {
        ShoppingCart cart = new ShoppingCart();
        when(shoppingCartService.addProduct(1, 5)).thenReturn(cart);
        mockMvc.perform(post("/cart/products/5").principal(principal))
                .andExpect(status().isCreated());
        verify(shoppingCartService).addProduct(1, 5);
    }
    @Test
    void updateQuantity_success() throws Exception {
        ShoppingCart cart = new ShoppingCart();
        when(shoppingCartService.updateQuantity(1, 5, 3)).thenReturn(cart);
        mockMvc.perform(put("/cart/products/5").principal(principal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":3}"))
                .andExpect(status().isOk());
        verify(shoppingCartService).updateQuantity(1, 5, 3);
    }

    @Test
    void updateQuantity_invalidQuantity() throws Exception {
        when(shoppingCartService.updateQuantity(1, 5, 0))
                .thenThrow(new ResponseStatusException(BAD_REQUEST, "Invalid quantity"));

        mockMvc.perform(put("/cart/products/5")
                        .principal(principal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":0}"))
                .andExpect(status().isBadRequest());
        verify(shoppingCartService)
                .updateQuantity(1, 5, 0);
    }
    @Test
    void clearCart_success() throws Exception {
        ShoppingCart cart = new ShoppingCart();
        when(shoppingCartService.clearCart(1)).thenReturn(cart);
        mockMvc.perform(delete("/cart").principal(principal))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        verify(shoppingCartService).clearCart(1);
    }
}