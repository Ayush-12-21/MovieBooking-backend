package com.movieticket.notification.kafka;

import com.movieticket.common.event.BookingCancelledEvent;
import com.movieticket.common.event.BookingCreatedEvent;
import com.movieticket.common.event.PaymentSuccessfulEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumes booking/payment lifecycle events published by Booking Service and
 * "sends" the corresponding notification. For this project the notification
 * channel is simply the application log - in a production system this is
 * where you'd plug in email/SMS/push providers.
 */
@Component
public class NotificationListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);

    @KafkaListener(topics = KafkaTopics.BOOKING_CREATED, groupId = "${spring.kafka.consumer.group-id}")
    public void onBookingCreated(BookingCreatedEvent event) {
        log.info("=====================================================");
        log.info("[NOTIFICATION] Booking Created");
        log.info("  Booking ID   : {}", event.getBookingId());
        log.info("  User ID      : {}", event.getUserId());
        log.info("  Show ID      : {}", event.getShowId());
        log.info("  Seats        : {}", event.getSeatIds());
        log.info("  Total Amount : {}", event.getTotalAmount());
        log.info("  Message      : Your booking #{} has been created. Please complete payment within 5 minutes to confirm your seats.", event.getBookingId());
        log.info("=====================================================");
    }

    @KafkaListener(topics = KafkaTopics.BOOKING_CANCELLED, groupId = "${spring.kafka.consumer.group-id}")
    public void onBookingCancelled(BookingCancelledEvent event) {
        log.info("=====================================================");
        log.info("[NOTIFICATION] Booking Cancelled");
        log.info("  Booking ID   : {}", event.getBookingId());
        log.info("  User ID      : {}", event.getUserId());
        log.info("  Reason       : {}", event.getReason());
        log.info("  Message      : Your booking #{} has been cancelled. Reason: {}", event.getBookingId(), event.getReason());
        log.info("=====================================================");
    }

    @KafkaListener(topics = KafkaTopics.PAYMENT_SUCCESSFUL, groupId = "${spring.kafka.consumer.group-id}")
    public void onPaymentSuccessful(PaymentSuccessfulEvent event) {
        log.info("=====================================================");
        log.info("[NOTIFICATION] Payment Successful");
        log.info("  Booking ID   : {}", event.getBookingId());
        log.info("  User ID      : {}", event.getUserId());
        log.info("  Amount       : {}", event.getAmount());
        log.info("  Message      : Payment received! Your booking #{} is now CONFIRMED. Enjoy the movie!", event.getBookingId());
        log.info("=====================================================");
    }
}
