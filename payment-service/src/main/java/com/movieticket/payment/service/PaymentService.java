package com.movieticket.payment.service;

import com.movieticket.payment.dto.PaymentRequest;
import com.movieticket.payment.dto.PaymentResponse;

public interface PaymentService {
    PaymentResponse pay(PaymentRequest request, Long userId);
    PaymentResponse refund(Long paymentId, Long userId, String role);
    PaymentResponse getById(Long id);
}
