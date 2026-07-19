package com.movieticket.payment.service.impl;

import com.movieticket.common.constants.PaymentStatus;
import com.movieticket.common.exception.BadRequestException;
import com.movieticket.common.exception.ForbiddenException;
import com.movieticket.common.exception.PaymentFailedException;
import com.movieticket.common.exception.ResourceNotFoundException;
import com.movieticket.payment.client.BookingServiceClient;
import com.movieticket.payment.dto.BookingInfo;
import com.movieticket.payment.dto.PaymentRequest;
import com.movieticket.payment.dto.PaymentResponse;
import com.movieticket.payment.entity.Payment;
import com.movieticket.payment.repository.PaymentRepository;
import com.movieticket.payment.service.PaymentService;
import com.movieticket.payment.service.strategy.PaymentStrategy;
import com.movieticket.payment.service.strategy.PaymentStrategyFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentServiceImpl implements PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentServiceImpl.class);

    private final PaymentRepository paymentRepository;
    private final PaymentStrategyFactory strategyFactory;
    private final BookingServiceClient bookingServiceClient;

    public PaymentServiceImpl(PaymentRepository paymentRepository,
                               PaymentStrategyFactory strategyFactory,
                               BookingServiceClient bookingServiceClient) {
        this.paymentRepository = paymentRepository;
        this.strategyFactory = strategyFactory;
        this.bookingServiceClient = bookingServiceClient;
    }

    @Override
    @Transactional
    public PaymentResponse pay(PaymentRequest request, Long userId) {
        BookingInfo booking = bookingServiceClient.getBooking(request.getBookingId());
        if (booking == null) {
            throw new ResourceNotFoundException("Booking not found with id " + request.getBookingId());
        }
        if (!booking.getUserId().equals(userId)) {
            throw new ForbiddenException("You do not have access to this booking");
        }
        if (!"PENDING_PAYMENT".equals(booking.getStatus())) {
            throw new BadRequestException("Booking " + booking.getId() + " is not awaiting payment (status=" + booking.getStatus() + ")");
        }

        PaymentStrategy strategy = strategyFactory.getStrategy(request.getMethod());

        Payment payment;
        try {
            String transactionId = strategy.process(booking.getTotalAmount());
            payment = new Payment(booking.getId(), booking.getTotalAmount(), request.getMethod(), PaymentStatus.SUCCESS, transactionId);
            paymentRepository.save(payment);
            log.info("Payment successful: bookingId={}, method={}, transactionId={}", booking.getId(), request.getMethod(), transactionId);

            // Tell Booking Service to confirm the booking; it will publish the PAYMENT_SUCCESSFUL kafka event.
            bookingServiceClient.confirmBooking(booking.getId());

        } catch (PaymentFailedException ex) {
            payment = new Payment(booking.getId(), booking.getTotalAmount(), request.getMethod(), PaymentStatus.FAILED,
                    "FAILED-" + System.currentTimeMillis());
            paymentRepository.save(payment);
            log.warn("Payment failed: bookingId={}, method={}, reason={}", booking.getId(), request.getMethod(), ex.getMessage());

            // Release the seat locks / cancel the booking since payment did not succeed.
            bookingServiceClient.failBooking(booking.getId());
            throw ex;
        }

        return toResponse(payment);
    }

    @Override
    @Transactional
    public PaymentResponse refund(Long paymentId, Long userId, String role) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id " + paymentId));

        if (payment.getStatus() != PaymentStatus.SUCCESS) {
            throw new BadRequestException("Only successful payments can be refunded (current status=" + payment.getStatus() + ")");
        }

        PaymentStrategy strategy = strategyFactory.getStrategy(payment.getMethod());
        strategy.refund(payment.getTransactionId(), payment.getAmount());

        payment.setStatus(PaymentStatus.REFUNDED);
        Payment saved = paymentRepository.save(payment);
        log.info("Payment refunded: id={}, bookingId={}", saved.getId(), saved.getBookingId());

        return toResponse(saved);
    }

    @Override
    public PaymentResponse getById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id " + id));
        return toResponse(payment);
    }

    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(), payment.getBookingId(), payment.getAmount(),
                payment.getMethod().name(), payment.getStatus().name(),
                payment.getTransactionId(), payment.getCreatedAt());
    }
}
