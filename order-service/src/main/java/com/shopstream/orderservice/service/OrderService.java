package com.shopstream.orderservice.service;

import com.shopstream.orderservice.dto.OrderResponse;
import com.shopstream.orderservice.dto.PageResponse;
import com.shopstream.orderservice.exception.OrderNotFoundException;
import com.shopstream.orderservice.repository.OrderRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(UUID orderId) {
        return orderRepository.findById(orderId)
                .map(OrderResponse::from)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> listOrders(UUID userId, Pageable requested) {
        Pageable pageable = PageRequest.of(
                requested.getPageNumber(),
                requested.getPageSize(),
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
        return PageResponse.from(orderRepository.findByUserId(userId, pageable).map(OrderResponse::from));
    }
}
