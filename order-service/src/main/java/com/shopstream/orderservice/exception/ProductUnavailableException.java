package com.shopstream.orderservice.exception;

public class ProductUnavailableException extends RuntimeException {

    public ProductUnavailableException(Long productId) {
        super("Product " + productId + " is not available");
    }
}
