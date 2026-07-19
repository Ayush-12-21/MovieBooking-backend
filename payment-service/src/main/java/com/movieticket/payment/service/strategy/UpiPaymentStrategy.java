package com.movieticket.payment.service.strategy;

import com.movieticket.common.exception.PaymentFailedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component("UPI")
public class UpiPaymentStrategy implements PaymentStrategy {

    private static final Logger log = LoggerFactory.getLogger(UpiPaymentStrategy.class);

    @Override
    public String process(BigDecimal amount) {
        log.info("Processing UPI payment of {}", amount);
        if (amount == null || amount.signum() <= 0) {
            throw new PaymentFailedException("UPI payment failed: invalid amount");
        }
        // Mock gateway call - in a real system this would call a UPI PSP (NPCI network).
        return "UPI-" + UUID.randomUUID();
    }

    @Override
    public void refund(String transactionId, BigDecimal amount) {
        log.info("Refunding UPI transaction {} amount={}", transactionId, amount);
    }
}
