package com.movieticket.payment.dto;

import jakarta.validation.constraints.NotNull;

public class RefundRequest {
    @NotNull(message = "paymentId is required")
    private Long paymentId;

    public Long getPaymentId() { return paymentId; }
    public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }
}
