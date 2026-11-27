package com.shopstream.inventoryservice.exception;

public class InventoryNotFoundException extends RuntimeException {

    public InventoryNotFoundException(Long productId) {
        super("No inventory found for product " + productId);
    }
}