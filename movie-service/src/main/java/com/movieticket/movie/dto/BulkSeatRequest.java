package com.movieticket.movie.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class BulkSeatRequest {
    @NotEmpty(message = "seats list must not be empty")
    @Valid
    private List<SeatRequest> seats;

    public List<SeatRequest> getSeats() { return seats; }
    public void setSeats(List<SeatRequest> seats) { this.seats = seats; }
}
