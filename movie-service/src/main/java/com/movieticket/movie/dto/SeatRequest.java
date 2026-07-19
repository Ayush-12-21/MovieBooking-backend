package com.movieticket.movie.dto;

import com.movieticket.common.constants.SeatType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class SeatRequest {
    @NotBlank(message = "seatNumber is required")
    private String seatNumber;

    @NotNull(message = "type is required")
    private SeatType type;

    public String getSeatNumber() { return seatNumber; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }
    public SeatType getType() { return type; }
    public void setType(SeatType type) { this.type = type; }
}
