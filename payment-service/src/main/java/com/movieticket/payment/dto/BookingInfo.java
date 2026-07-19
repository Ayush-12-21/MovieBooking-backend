package com.movieticket.payment.dto;

import java.math.BigDecimal;
import java.util.List;

/** Mirrors the shape returned by booking-service's internal /internal/bookings/{id} endpoint. */
public class BookingInfo {
    private Long id;
    private Long userId;
    private Long showId;
    private String status;
    private BigDecimal totalAmount;
    private List<Long> seatIds;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getShowId() { return showId; }
    public void setShowId(Long showId) { this.showId = showId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public List<Long> getSeatIds() { return seatIds; }
    public void setSeatIds(List<Long> seatIds) { this.seatIds = seatIds; }
}
