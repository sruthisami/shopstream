package com.shopstream.orderservice.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "cart", url = "${app.services.cart.url}")
public interface CartClient {

    @GetMapping("/internal/carts/{userId}")
    CartDto getCart(@PathVariable("userId") UUID userId);

    @DeleteMapping("/internal/carts/{userId}")
    void clearCart(@PathVariable("userId") UUID userId);

    @JsonIgnoreProperties(ignoreUnknown = true)
    record CartDto(UUID userId, List<CartItemDto> items, int totalQuantity) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record CartItemDto(Long productId, int quantity) {
    }
}
