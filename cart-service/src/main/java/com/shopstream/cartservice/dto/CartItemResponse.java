package com.shopstream.cartservice.dto;

import com.shopstream.cartservice.model.CartItem;

public record CartItemResponse(Long productId, int quantity) {

    public static CartItemResponse from(CartItem item) {
        return new CartItemResponse(item.getProductId(), item.getQuantity());
    }
}
