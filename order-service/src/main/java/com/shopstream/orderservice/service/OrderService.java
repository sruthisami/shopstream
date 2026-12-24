package com.shopstream.orderservice.service;

import com.shopstream.orderservice.client.CartClient;
import com.shopstream.orderservice.client.CartClient.CartDto;
import com.shopstream.orderservice.client.CartClient.CartItemDto;
import com.shopstream.orderservice.client.InventoryClient;
import com.shopstream.orderservice.client.InventoryClient.StockChangeRequest;
import com.shopstream.orderservice.client.PaymentClient;
import com.shopstream.orderservice.client.PaymentClient.CreatePaymentRequest;
import com.shopstream.orderservice.client.PaymentClient.PaymentDto;
import com.shopstream.orderservice.client.PaymentClient.PaymentStatus;
import com.shopstream.orderservice.client.ProductClient;
import com.shopstream.orderservice.client.ProductClient.ProductDto;
import com.shopstream.orderservice.dto.OrderResponse;
import com.shopstream.orderservice.dto.PageResponse;
import com.shopstream.orderservice.exception.CartEmptyException;
import com.shopstream.orderservice.exception.DownstreamHttpException;
import com.shopstream.orderservice.exception.InsufficientStockException;
import com.shopstream.orderservice.exception.OrderNotFoundException;
import com.shopstream.orderservice.exception.OrderTotalTooLargeException;
import com.shopstream.orderservice.exception.ProductUnavailableException;
import com.shopstream.orderservice.repository.OrderRepository;
import com.shopstream.orderservice.service.OrderWriter.PendingOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private static final BigDecimal MAX_ORDER_TOTAL = new BigDecimal("10000000");

    private final OrderRepository orderRepository;
    private final OrderWriter orderWriter;
    private final CartClient cartClient;
    private final ProductClient productClient;
    private final InventoryClient inventoryClient;
    private final PaymentClient paymentClient;

    public OrderService(OrderRepository orderRepository, OrderWriter orderWriter,
                        CartClient cartClient, ProductClient productClient,
                        InventoryClient inventoryClient, PaymentClient paymentClient) {
        this.orderRepository = orderRepository;
        this.orderWriter = orderWriter;
        this.cartClient = cartClient;
        this.productClient = productClient;
        this.inventoryClient = inventoryClient;
        this.paymentClient = paymentClient;
    }

    // An order that belongs to someone else answers 404, so its existence is not revealed.
    @Transactional(readOnly = true)
    public OrderResponse getOrder(UUID orderId, UUID userId) {
        return orderRepository.findById(orderId)
                .filter(order -> order.getUserId().equals(userId))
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

    // Deliberately NOT @Transactional: this method makes HTTP calls, and a database
    // transaction must never stay open while we wait for another service.
    public OrderResponse checkout(UUID userId) {
        CartDto cart = cartClient.getCart(userId);
        if (cart.items() == null || cart.items().isEmpty()) {
            throw new CartEmptyException(userId);
        }

        List<OrderLine> lines = priceLines(cart);
        requireTotalWithinLimit(lines);
        List<OrderLine> reserved = reserveAll(lines);

        PendingOrder pending;
        try {
            pending = orderWriter.createPending(userId, lines);
        } catch (RuntimeException ex) {
            releaseAll(reserved);
            throw ex;
        }

        // A 4xx from Payment is a definite "rejected, nothing charged", so we release the
        // stock and mark the order PAYMENT_FAILED. A timeout, connection error or 5xx means
        // we do not know whether the charge happened, so nothing is undone on purpose:
        // the order stays PENDING and the stock stays reserved.
        PaymentDto payment;
        try {
            payment = paymentClient.createPayment(
                    new CreatePaymentRequest(pending.id(), pending.totalAmount()));
        } catch (DownstreamHttpException ex) {
            if (ex.getStatus() >= 400 && ex.getStatus() < 500) {
                releaseAll(reserved);
                orderWriter.markPaymentFailed(pending.id(), null);
            }
            throw ex;
        }

        if (payment.status() == PaymentStatus.SUCCESS) {
            OrderResponse paid = orderWriter.markPaid(pending.id(), payment.id());
            clearCartQuietly(userId, pending.id());
            return paid;
        }

        releaseAll(reserved);
        return orderWriter.markPaymentFailed(pending.id(), payment.id());
    }

    private List<OrderLine> priceLines(CartDto cart) {
        List<OrderLine> lines = new ArrayList<>();
        for (CartItemDto item : cart.items()) {
            try {
                ProductDto product = productClient.getProduct(item.productId());
                lines.add(new OrderLine(item.productId(), product.name(), product.price(), item.quantity()));
            } catch (DownstreamHttpException ex) {
                if (ex.getStatus() == 404) {
                    throw new ProductUnavailableException(item.productId());
                }
                throw ex;
            }
        }
        return lines;
    }

    // Payment rejects amounts above this, so refuse before anything is reserved.
    private void requireTotalWithinLimit(List<OrderLine> lines) {
        BigDecimal total = lines.stream()
                .map(line -> line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (total.compareTo(MAX_ORDER_TOTAL) > 0) {
            throw new OrderTotalTooLargeException(total, MAX_ORDER_TOTAL);
        }
    }

    private List<OrderLine> reserveAll(List<OrderLine> lines) {
        List<OrderLine> reserved = new ArrayList<>();
        for (OrderLine line : lines) {
            try {
                inventoryClient.reserve(line.productId(), new StockChangeRequest(line.quantity()));
                reserved.add(line);
            } catch (DownstreamHttpException ex) {
                releaseAll(reserved);
                if (ex.getStatus() == 404 || ex.getStatus() == 409) {
                    throw new InsufficientStockException(line.productId());
                }
                throw ex;
            } catch (RuntimeException ex) {
                releaseAll(reserved);
                throw ex;
            }
        }
        return reserved;
    }

    private void releaseAll(List<OrderLine> reserved) {
        for (OrderLine line : reserved) {
            try {
                inventoryClient.release(line.productId(), new StockChangeRequest(line.quantity()));
            } catch (Exception ex) {
                log.error("COMPENSATION FAILED: could not release {} units of product {}; stock is leaked",
                        line.quantity(), line.productId(), ex);
            }
        }
    }

    private void clearCartQuietly(UUID userId, UUID orderId) {
        try {
            cartClient.clearCart(userId);
        } catch (Exception ex) {
            log.error("Order {} is PAID but the cart of user {} could not be cleared", orderId, userId, ex);
        }
    }
}
