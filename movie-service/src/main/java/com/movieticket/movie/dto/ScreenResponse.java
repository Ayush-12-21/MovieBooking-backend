package com.movieticket.movie.dto;

import java.io.Serializable;

public class ScreenResponse implements Serializable {
    private Long id;
    private String name;
    private Long theatreId;
    private String theatreName;

    public ScreenResponse() {
    }

    public ScreenResponse(Long id, String name, Long theatreId, String theatreName) {
        this.id = id;
        this.name = name;
        this.theatreId = theatreId;
        this.theatreName = theatreName;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Long getTheatreId() { return theatreId; }
    public void setTheatreId(Long theatreId) { this.theatreId = theatreId; }
    public String getTheatreName() { return theatreName; }
    public void setTheatreName(String theatreName) { this.theatreName = theatreName; }
}
