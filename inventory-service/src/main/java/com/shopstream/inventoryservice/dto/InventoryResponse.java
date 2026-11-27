package com.shopstream.inventoryservice.dto;

import com.shopstream.inventoryservice.model.InventoryItem;

public record InventoryResponse(Long productId, int availableQuantity, int reservedQuantity) {

    public static InventoryResponse from(InventoryItem item) {
        return new InventoryResponse(item.getProductId(), item.getAvailableQuantity(), item.getReservedQuantity());
    }
}
