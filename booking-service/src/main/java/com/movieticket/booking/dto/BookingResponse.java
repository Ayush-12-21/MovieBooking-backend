package com.movieticket.booking.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class BookingResponse {
    private Long id;
    private Long userId;
    private Long showId;
    private String status;
    private BigDecimal totalAmount;
    private List<Long> seatIds;
    private Instant createdAt;

    public BookingResponse() {
    }

    public BookingResponse(Long id, Long userId, Long showId, String status, BigDecimal totalAmount, List<Long> seatIds, Instant createdAt) {
        this.id = id;
        this.userId = userId;
        this.showId = showId;
        this.status = status;
        this.totalAmount = totalAmount;
        this.seatIds = seatIds;
        this.createdAt = createdAt;
    }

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
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
