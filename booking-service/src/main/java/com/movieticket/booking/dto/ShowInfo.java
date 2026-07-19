package com.movieticket.booking.dto;

/** Mirrors the shape returned by movie-service's /api/shows/detail/{id} endpoint. */
public class ShowInfo {
    private Long id;
    private Long movieId;
    private String movieTitle;
    private Long screenId;
    private Double basePrice;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getMovieId() { return movieId; }
    public void setMovieId(Long movieId) { this.movieId = movieId; }
    public String getMovieTitle() { return movieTitle; }
    public void setMovieTitle(String movieTitle) { this.movieTitle = movieTitle; }
    public Long getScreenId() { return screenId; }
    public void setScreenId(Long screenId) { this.screenId = screenId; }
    public Double getBasePrice() { return basePrice; }
    public void setBasePrice(Double basePrice) { this.basePrice = basePrice; }
}
