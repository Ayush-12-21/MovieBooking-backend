package com.movieticket.payment.repository;

import com.movieticket.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByBookingId(Long bookingId);
    Optional<Payment> findTopByBookingIdOrderByCreatedAtDesc(Long bookingId);
}
