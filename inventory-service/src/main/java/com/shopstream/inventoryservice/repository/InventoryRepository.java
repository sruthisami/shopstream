package com.shopstream.inventoryservice.repository;

import com.shopstream.inventoryservice.model.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface InventoryRepository extends JpaRepository<InventoryItem, Long> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update InventoryItem i
               set i.availableQuantity = i.availableQuantity - :quantity,
                   i.reservedQuantity = i.reservedQuantity + :quantity,
                   i.updatedAt = :now
             where i.productId = :productId
               and i.availableQuantity >= :quantity
            """)
    int reserve(@Param("productId") Long productId, @Param("quantity") int quantity, @Param("now") Instant now);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update InventoryItem i
               set i.availableQuantity = i.availableQuantity + :quantity,
                   i.reservedQuantity = i.reservedQuantity - :quantity,
                   i.updatedAt = :now
             where i.productId = :productId
               and i.reservedQuantity >= :quantity
            """)
    int release(@Param("productId") Long productId, @Param("quantity") int quantity, @Param("now") Instant now);

    // Touches only available_quantity, so a concurrent reserve or release is never overwritten.
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update InventoryItem i
            set i.availableQuantity = :quantity,
                i.updatedAt = :now
            where i.productId = :productId
            """)
    int setAvailable(@Param("productId") Long productId, @Param("quantity") int quantity, @Param("now") Instant now);
}
