package com.shopstream.inventoryservice.exception;

public class InvalidReleaseException extends RuntimeException {

    public InvalidReleaseException(Long productId, int requested) {
        super("Cannot release " + requested + " for product " + productId + ": fewer are reserved");
    }
}
