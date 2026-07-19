package com.movieticket.movie.dto;

import java.io.Serializable;

public class MovieResponse implements Serializable {
    private Long id;
    private String title;
    private Integer duration;
    private String language;
    private String genre;

    public MovieResponse() {
    }

    public MovieResponse(Long id, String title, Integer duration, String language, String genre) {
        this.id = id;
        this.title = title;
        this.duration = duration;
        this.language = language;
        this.genre = genre;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
}
