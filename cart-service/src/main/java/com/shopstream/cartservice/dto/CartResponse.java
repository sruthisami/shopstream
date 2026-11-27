package com.shopstream.cartservice.dto;

import java.util.List;
import java.util.UUID;

public record CartResponse(UUID userId, List<CartItemResponse> items, int totalQuantity) {

    public static CartResponse of(UUID userId, List<CartItemResponse> items) {
        int total = items.stream().mapToInt(CartItemResponse::quantity).sum();
        return new CartResponse(userId, items, total);
    }
}
