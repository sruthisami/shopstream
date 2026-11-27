package com.shopstream.cartservice.service;

import com.shopstream.cartservice.dto.CartItemResponse;
import com.shopstream.cartservice.dto.CartResponse;
import com.shopstream.cartservice.exception.CartItemNotFoundException;
import com.shopstream.cartservice.exception.InvalidParameterException;
import com.shopstream.cartservice.model.CartItem;
import com.shopstream.cartservice.repository.CartItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;

    public CartService(CartItemRepository cartItemRepository) {
        this.cartItemRepository = cartItemRepository;
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(UUID userId) {
        return toResponse(userId);
    }

    @Transactional
    public CartResponse setItemQuantity(UUID userId, Long productId, int quantity) {
        requireValid(productId);
        CartItem existing = cartItemRepository.findByUserIdAndProductId(userId, productId).orElse(null);
        if (existing == null) {
            cartItemRepository.saveAndFlush(new CartItem(userId, productId, quantity));
        } else {
            existing.updateQuantity(quantity);
        }
        return toResponse(userId);
    }

    @Transactional
    public void removeItem(UUID userId, Long productId) {
        requireValid(productId);
        if (cartItemRepository.deleteByUserIdAndProductId(userId, productId) == 0) {
            throw new CartItemNotFoundException(productId);
        }
    }

    @Transactional
    public void clearCart(UUID userId) {
        cartItemRepository.deleteByUserId(userId);
    }

    private CartResponse toResponse(UUID userId) {
        List<CartItemResponse> items = cartItemRepository
                .findByUserIdOrderByCreatedAtAscIdAsc(userId).stream()
                .map(CartItemResponse::from)
                .toList();
        return CartResponse.of(userId, items);
    }

    private void requireValid(Long productId) {
        if (productId == null || productId < 1) {
            throw new InvalidParameterException("productId must be a positive number");
        }
    }
}
