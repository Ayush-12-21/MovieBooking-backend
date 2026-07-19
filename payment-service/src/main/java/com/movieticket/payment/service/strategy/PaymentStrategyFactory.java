package com.movieticket.payment.service.strategy;

import com.movieticket.common.constants.PaymentMethod;
import com.movieticket.common.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PaymentStrategyFactory {

    private final Map<String, PaymentStrategy> strategies;

    public PaymentStrategyFactory(Map<String, PaymentStrategy> strategies) {
        this.strategies = strategies;
    }

    public PaymentStrategy getStrategy(PaymentMethod method) {
        PaymentStrategy strategy = strategies.get(method.name());
        if (strategy == null) {
            throw new BadRequestException("Unsupported payment method: " + method);
        }
        return strategy;
    }
}
