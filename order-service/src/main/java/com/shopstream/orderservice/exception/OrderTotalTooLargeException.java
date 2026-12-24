package com.shopstream.orderservice.exception;

import java.math.BigDecimal;

public class OrderTotalTooLargeException extends RuntimeException {

    public OrderTotalTooLargeException(BigDecimal total, BigDecimal maximum) {
        super("The order total " + total + " is above the maximum of " + maximum);
    }
}
