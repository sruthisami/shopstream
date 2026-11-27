package com.shopstream.inventoryservice.controller;

import com.shopstream.inventoryservice.dto.InventoryResponse;
import com.shopstream.inventoryservice.dto.SetStockRequest;
import com.shopstream.inventoryservice.dto.StockChangeRequest;
import com.shopstream.inventoryservice.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/{productId}")
    public InventoryResponse getStock(@PathVariable Long productId) {
        return inventoryService.getStock(productId);
    }

    @PutMapping("/{productId}")
    public InventoryResponse setStock(@PathVariable Long productId,
                                      @Valid @RequestBody SetStockRequest request) {
        return inventoryService.setStock(productId, request.quantity());
    }

    @PostMapping("/{productId}/reserve")
    public InventoryResponse reserve(@PathVariable Long productId,
                                     @Valid @RequestBody StockChangeRequest request) {
        return inventoryService.reserve(productId, request.quantity());
    }

    @PostMapping("/{productId}/release")
    public InventoryResponse release(@PathVariable Long productId,
                                     @Valid @RequestBody StockChangeRequest request) {
        return inventoryService.release(productId, request.quantity());
    }
}
