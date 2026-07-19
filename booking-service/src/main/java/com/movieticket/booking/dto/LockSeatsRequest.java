package com.movieticket.booking.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class LockSeatsRequest {
    @NotNull(message = "showId is required")
    private Long showId;

    @NotEmpty(message = "seatIds must not be empty")
    private List<Long> seatIds;

    public Long getShowId() { return showId; }
    public void setShowId(Long showId) { this.showId = showId; }
    public List<Long> getSeatIds() { return seatIds; }
    public void setSeatIds(List<Long> seatIds) { this.seatIds = seatIds; }
}
