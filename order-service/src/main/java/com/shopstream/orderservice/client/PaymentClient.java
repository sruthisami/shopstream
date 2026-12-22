package com.shopstream.orderservice.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.math.BigDecimal;
import java.util.UUID;

@FeignClient(name = "payment", url = "${app.services.payment.url}")
public interface PaymentClient {

    @PostMapping("/payments")
    PaymentDto createPayment(@RequestBody CreatePaymentRequest request);

    record CreatePaymentRequest(UUID orderId, BigDecimal amount) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record PaymentDto(UUID id, UUID orderId, BigDecimal amount, PaymentStatus status, String failureReason) {
    }

    enum PaymentStatus {
        SUCCESS,
        FAILED
    }
}
