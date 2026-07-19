package com.movieticket.movie.dto;

import com.movieticket.common.constants.SeatType;

import java.io.Serializable;

public class SeatResponse implements Serializable {
    private Long id;
    private String seatNumber;
    private SeatType type;

    public SeatResponse() {
    }

    public SeatResponse(Long id, String seatNumber, SeatType type) {
        this.id = id;
        this.seatNumber = seatNumber;
        this.type = type;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSeatNumber() { return seatNumber; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }
    public SeatType getType() { return type; }
    public void setType(SeatType type) { this.type = type; }
}
