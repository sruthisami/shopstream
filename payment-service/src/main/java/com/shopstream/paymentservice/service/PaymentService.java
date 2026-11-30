package com.shopstream.paymentservice.service;

import com.shopstream.paymentservice.dto.CreatePaymentRequest;
import com.shopstream.paymentservice.dto.PaymentResponse;
import com.shopstream.paymentservice.exception.PaymentNotFoundException;
import com.shopstream.paymentservice.model.Payment;
import com.shopstream.paymentservice.model.PaymentStatus;
import com.shopstream.paymentservice.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class PaymentService {

    private static final BigDecimal DECLINE_ABOVE = new BigDecimal("100000");

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public PaymentResponse createPayment(CreatePaymentRequest request) {
        BigDecimal amount = request.amount().setScale(2);

        Payment payment = amount.compareTo(DECLINE_ABOVE) > 0
                ? new Payment(request.orderId(), amount, PaymentStatus.FAILED,
                        "Amount exceeds the simulated limit of " + DECLINE_ABOVE)
                : new Payment(request.orderId(), amount, PaymentStatus.SUCCESS, null);

        return PaymentResponse.from(paymentRepository.saveAndFlush(payment));
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPayment(UUID paymentId) {
        return paymentRepository.findById(paymentId)
                .map(PaymentResponse::from)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId));
    }
}
