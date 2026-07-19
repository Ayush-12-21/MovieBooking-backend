package com.movieticket.booking.dto;

/** Mirrors the seat shape returned by movie-service's /api/seats/{showId} endpoint. */
public class SeatInfo {
    private Long id;
    private String seatNumber;
    private String type; // SILVER, GOLD, PLATINUM

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSeatNumber() { return seatNumber; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}
