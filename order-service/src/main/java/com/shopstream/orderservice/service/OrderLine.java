package com.shopstream.orderservice.service;

import java.math.BigDecimal;

public record OrderLine(Long productId, String productName, BigDecimal unitPrice, int quantity) {
}
