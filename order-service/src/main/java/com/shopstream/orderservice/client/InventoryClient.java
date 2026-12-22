package com.shopstream.orderservice.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "inventory", url = "${app.services.inventory.url}")
public interface InventoryClient {

    @PostMapping("/inventory/{productId}/reserve")
    InventoryDto reserve(@PathVariable("productId") Long productId, @RequestBody StockChangeRequest request);

    @PostMapping("/inventory/{productId}/release")
    InventoryDto release(@PathVariable("productId") Long productId, @RequestBody StockChangeRequest request);

    record StockChangeRequest(int quantity) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record InventoryDto(Long productId, int availableQuantity, int reservedQuantity) {
    }
}
