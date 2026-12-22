package com.shopstream.orderservice.service;

import com.shopstream.orderservice.dto.OrderResponse;
import com.shopstream.orderservice.exception.OrderNotFoundException;
import com.shopstream.orderservice.model.Order;
import com.shopstream.orderservice.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class OrderWriter {

    public record PendingOrder(UUID id, BigDecimal totalAmount) {
    }

    private final OrderRepository orderRepository;

    public OrderWriter(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public PendingOrder createPending(UUID userId, List<OrderLine> lines) {
        Order order = new Order(userId);
        for (OrderLine line : lines) {
            order.addItem(line.productId(), line.productName(), line.unitPrice(), line.quantity());
        }
        Order saved = orderRepository.save(order);
        return new PendingOrder(saved.getId(), saved.getTotalAmount());
    }

    @Transactional
    public OrderResponse markPaid(UUID orderId, UUID paymentId) {
        Order order = find(orderId);
        order.markPaid(paymentId);
        return OrderResponse.from(order);
    }

    @Transactional
    public OrderResponse markPaymentFailed(UUID orderId, UUID paymentId) {
        Order order = find(orderId);
        order.markPaymentFailed(paymentId);
        return OrderResponse.from(order);
    }

    private Order find(UUID orderId) {
        return orderRepository.findById(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
    }
}
