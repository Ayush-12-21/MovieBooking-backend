package com.movieticket.movie.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ScreenRequest {
    @NotBlank(message = "Name is required")
    private String name;

    @NotNull(message = "theatreId is required")
    private Long theatreId;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Long getTheatreId() { return theatreId; }
    public void setTheatreId(Long theatreId) { this.theatreId = theatreId; }
}
