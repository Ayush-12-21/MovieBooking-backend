package com.movieticket.booking.kafka;

import com.movieticket.common.event.BookingCancelledEvent;
import com.movieticket.common.event.BookingCreatedEvent;
import com.movieticket.common.event.PaymentSuccessfulEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class BookingEventProducer {

    private static final Logger log = LoggerFactory.getLogger(BookingEventProducer.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public BookingEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishBookingCreated(BookingCreatedEvent event) {
        kafkaTemplate.send(KafkaTopics.BOOKING_CREATED, String.valueOf(event.getBookingId()), event);
        log.info("Published BOOKING_CREATED event for bookingId={}", event.getBookingId());
    }

    public void publishBookingCancelled(BookingCancelledEvent event) {
        kafkaTemplate.send(KafkaTopics.BOOKING_CANCELLED, String.valueOf(event.getBookingId()), event);
        log.info("Published BOOKING_CANCELLED event for bookingId={}", event.getBookingId());
    }

    public void publishPaymentSuccessful(PaymentSuccessfulEvent event) {
        kafkaTemplate.send(KafkaTopics.PAYMENT_SUCCESSFUL, String.valueOf(event.getBookingId()), event);
        log.info("Published PAYMENT_SUCCESSFUL event for bookingId={}", event.getBookingId());
    }
}
