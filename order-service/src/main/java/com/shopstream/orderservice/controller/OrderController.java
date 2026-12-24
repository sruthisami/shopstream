package com.shopstream.orderservice.controller;

import com.shopstream.orderservice.dto.OrderResponse;
import com.shopstream.orderservice.dto.PageResponse;
import com.shopstream.orderservice.service.OrderService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

// Every endpoint works on the logged-in user's own orders. The user id is the token's subject.
@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse checkout(Authentication authentication) {
        return orderService.checkout(userId(authentication));
    }

    @GetMapping("/{orderId}")
    public OrderResponse getOrder(Authentication authentication, @PathVariable UUID orderId) {
        return orderService.getOrder(orderId, userId(authentication));
    }

    @GetMapping
    public PageResponse<OrderResponse> listOrders(Authentication authentication, Pageable pageable) {
        return orderService.listOrders(userId(authentication), pageable);
    }

    private static UUID userId(Authentication authentication) {
        return UUID.fromString(authentication.getName());
    }
}
