package com.shopstream.orderservice.exception;

import java.util.UUID;

public class CartEmptyException extends RuntimeException {

    public CartEmptyException(UUID userId) {
        super("The cart of user " + userId + " is empty");
    }
}
