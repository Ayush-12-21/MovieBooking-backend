package com.movieticket.payment.service.strategy;

import com.movieticket.common.exception.PaymentFailedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component("CARD")
public class CardPaymentStrategy implements PaymentStrategy {

    private static final Logger log = LoggerFactory.getLogger(CardPaymentStrategy.class);

    @Override
    public String process(BigDecimal amount) {
        log.info("Processing CARD payment of {}", amount);
        if (amount == null || amount.signum() <= 0) {
            throw new PaymentFailedException("Card payment failed: invalid amount");
        }
        // Mock gateway call - in a real system this would call a card network / PSP.
        return "CARD-" + UUID.randomUUID();
    }

    @Override
    public void refund(String transactionId, BigDecimal amount) {
        log.info("Refunding CARD transaction {} amount={}", transactionId, amount);
    }
}
