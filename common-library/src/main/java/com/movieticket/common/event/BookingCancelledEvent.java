package com.movieticket.common.event;

import java.io.Serializable;
import java.time.Instant;

public class BookingCancelledEvent implements Serializable {
    private Long bookingId;
    private Long userId;
    private String reason;
    private Instant timestamp = Instant.now();

    public BookingCancelledEvent() {
    }

    public BookingCancelledEvent(Long bookingId, Long userId, String reason) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.reason = reason;
    }

    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
}
