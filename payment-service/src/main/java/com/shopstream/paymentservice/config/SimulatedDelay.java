package com.shopstream.paymentservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SimulatedDelay {

    private final long delayMs;

    public SimulatedDelay(@Value("${app.payment.simulated-delay-ms:0}") long delayMs) {
        this.delayMs = delayMs;
    }

    /** Sleeps for the configured time. Does nothing when the delay is 0 (the default). */
    public void apply() {
        if (delayMs <= 0) {
            return;
        }
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
