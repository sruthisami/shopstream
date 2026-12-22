package com.shopstream.orderservice.controller;

import com.shopstream.orderservice.dto.CreateOrderRequest;
import com.shopstream.orderservice.dto.OrderResponse;
import com.shopstream.orderservice.dto.PageResponse;
import com.shopstream.orderservice.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse checkout(@Valid @RequestBody CreateOrderRequest request) {
        return orderService.checkout(request.userId());
    }

    @GetMapping("/{orderId}")
    public OrderResponse getOrder(@PathVariable UUID orderId) {
        return orderService.getOrder(orderId);
    }

    @GetMapping
    public PageResponse<OrderResponse> listOrders(@RequestParam UUID userId, Pageable pageable) {
        return orderService.listOrders(userId, pageable);
    }
}
