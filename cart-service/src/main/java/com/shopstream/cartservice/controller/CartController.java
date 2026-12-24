package com.shopstream.cartservice.controller;

import com.shopstream.cartservice.dto.CartResponse;
import com.shopstream.cartservice.dto.SetQuantityRequest;
import com.shopstream.cartservice.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

// The cart of the logged-in user. The user id is the token's subject, never a path value.
@RestController
@RequestMapping("/carts/me")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public CartResponse getCart(Authentication authentication) {
        return cartService.getCart(userId(authentication));
    }

    @PutMapping("/items/{productId}")
    public CartResponse setItemQuantity(Authentication authentication,
                                        @PathVariable Long productId,
                                        @Valid @RequestBody SetQuantityRequest request) {
        return cartService.setItemQuantity(userId(authentication), productId, request.quantity());
    }

    @DeleteMapping("/items/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeItem(Authentication authentication, @PathVariable Long productId) {
        cartService.removeItem(userId(authentication), productId);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearCart(Authentication authentication) {
        cartService.clearCart(userId(authentication));
    }

    private static UUID userId(Authentication authentication) {
        return UUID.fromString(authentication.getName());
    }
}
