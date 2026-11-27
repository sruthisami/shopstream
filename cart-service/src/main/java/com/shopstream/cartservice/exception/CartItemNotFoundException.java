package com.shopstream.cartservice.exception;

public class CartItemNotFoundException extends RuntimeException {

    public CartItemNotFoundException(Long productId) {
        super("Product " + productId + " is not in this cart");
    }
}
