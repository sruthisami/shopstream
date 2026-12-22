package com.shopstream.orderservice.client;

import com.shopstream.orderservice.client.CartClient.CartDto;
import com.shopstream.orderservice.client.InventoryClient.InventoryDto;
import com.shopstream.orderservice.client.InventoryClient.StockChangeRequest;
import com.shopstream.orderservice.client.PaymentClient.CreatePaymentRequest;
import com.shopstream.orderservice.client.PaymentClient.PaymentDto;
import com.shopstream.orderservice.client.ProductClient.ProductDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.UUID;

// TEMPORARY: delete after Step 5
@RestController
@RequestMapping("/probe")
public class ProbeController {

    private final ProductClient productClient;
    private final InventoryClient inventoryClient;
    private final CartClient cartClient;
    private final PaymentClient paymentClient;

    public ProbeController(ProductClient productClient, InventoryClient inventoryClient,
                           CartClient cartClient, PaymentClient paymentClient) {
        this.productClient = productClient;
        this.inventoryClient = inventoryClient;
        this.cartClient = cartClient;
        this.paymentClient = paymentClient;
    }

    @GetMapping("/product/{id}")
    public ProductDto product(@PathVariable Long id) {
        return productClient.getProduct(id);
    }

    @GetMapping("/cart/{userId}")
    public CartDto cart(@PathVariable UUID userId) {
        return cartClient.getCart(userId);
    }

    @PostMapping("/reserve/{productId}")
    public InventoryDto reserve(@PathVariable Long productId) {
        return inventoryClient.reserve(productId, new StockChangeRequest(1));
    }

    @PostMapping("/release/{productId}")
    public InventoryDto release(@PathVariable Long productId) {
        return inventoryClient.release(productId, new StockChangeRequest(1));
    }

    @PostMapping("/pay")
    public PaymentDto pay(@RequestParam BigDecimal amount) {
        return paymentClient.createPayment(new CreatePaymentRequest(UUID.randomUUID(), amount));
    }
}
