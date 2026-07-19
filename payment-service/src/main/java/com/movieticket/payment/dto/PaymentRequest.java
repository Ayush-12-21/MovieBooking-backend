package com.movieticket.payment.dto;

import com.movieticket.common.constants.PaymentMethod;
import jakarta.validation.constraints.NotNull;

public class PaymentRequest {
    @NotNull(message = "bookingId is required")
    private Long bookingId;

    @NotNull(message = "method is required")
    private PaymentMethod method;

    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
    public PaymentMethod getMethod() { return method; }
    public void setMethod(PaymentMethod method) { this.method = method; }
}
