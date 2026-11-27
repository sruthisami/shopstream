package com.shopstream.cartservice.repository;

import com.shopstream.cartservice.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CartItemRepository extends JpaRepository<CartItem, UUID> {

    List<CartItem> findByUserIdOrderByCreatedAtAscIdAsc(UUID userId);

    Optional<CartItem> findByUserIdAndProductId(UUID userId, Long productId);

    long deleteByUserIdAndProductId(UUID userId, Long productId);

    long deleteByUserId(UUID userId);
}
