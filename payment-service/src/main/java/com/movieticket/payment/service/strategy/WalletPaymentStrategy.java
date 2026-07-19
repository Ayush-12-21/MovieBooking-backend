package com.movieticket.payment.service.strategy;

import com.movieticket.common.exception.PaymentFailedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component("WALLET")
public class WalletPaymentStrategy implements PaymentStrategy {

    private static final Logger log = LoggerFactory.getLogger(WalletPaymentStrategy.class);

    @Override
    public String process(BigDecimal amount) {
        log.info("Processing WALLET payment of {}", amount);
        if (amount == null || amount.signum() <= 0) {
            throw new PaymentFailedException("Wallet payment failed: invalid amount");
        }
        // Mock gateway call - in a real system this would debit an internal wallet ledger.
        return "WALLET-" + UUID.randomUUID();
    }

    @Override
    public void refund(String transactionId, BigDecimal amount) {
        log.info("Refunding WALLET transaction {} amount={}", transactionId, amount);
    }
}
