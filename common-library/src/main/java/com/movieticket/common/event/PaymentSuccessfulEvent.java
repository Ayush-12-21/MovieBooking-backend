package com.movieticket.common.event;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

public class PaymentSuccessfulEvent implements Serializable {
    private Long bookingId;
    private Long userId;
    private Long paymentId;
    private BigDecimal amount;
    private String method;
    private String transactionId;
    private Instant timestamp = Instant.now();

    public PaymentSuccessfulEvent() {
    }

    public PaymentSuccessfulEvent(Long bookingId, Long userId, Long paymentId, BigDecimal amount, String method, String transactionId) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.paymentId = paymentId;
        this.amount = amount;
        this.method = method;
        this.transactionId = transactionId;
    }

    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getPaymentId() { return paymentId; }
    public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
}
