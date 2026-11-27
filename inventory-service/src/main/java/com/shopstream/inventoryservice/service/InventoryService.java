package com.shopstream.inventoryservice.service;

import com.shopstream.inventoryservice.dto.InventoryResponse;
import com.shopstream.inventoryservice.exception.InvalidParameterException;
import com.shopstream.inventoryservice.exception.InventoryNotFoundException;
import com.shopstream.inventoryservice.model.InventoryItem;
import com.shopstream.inventoryservice.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional(readOnly = true)
    public InventoryResponse getStock(Long productId) {
        requireValid(productId);
        return InventoryResponse.from(find(productId));
    }

    @Transactional
    public InventoryResponse setStock(Long productId, int quantity) {
        requireValid(productId);
        InventoryItem item = inventoryRepository.findById(productId)
                .map(existing -> {
                    existing.updateAvailableQuantity(quantity);
                    return existing;
                })
                .orElseGet(() -> inventoryRepository.saveAndFlush(new InventoryItem(productId, quantity)));
        return InventoryResponse.from(item);
    }

    private InventoryItem find(Long productId) {
        return inventoryRepository.findById(productId)
                .orElseThrow(() -> new InventoryNotFoundException(productId));
    }

    private void requireValid(Long productId) {
        if (productId == null || productId < 1) {
            throw new InvalidParameterException("productId must be a positive number");
        }
    }
}
