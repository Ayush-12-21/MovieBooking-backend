package com.movieticket.booking.kafka;

public final class KafkaTopics {
    public static final String BOOKING_CREATED = "booking.created";
    public static final String BOOKING_CANCELLED = "booking.cancelled";
    public static final String PAYMENT_SUCCESSFUL = "payment.successful";

    private KafkaTopics() {
    }
}
