package com.movieticket.movie.service;

import com.movieticket.movie.dto.TheatreRequest;
import com.movieticket.movie.dto.TheatreResponse;

import java.util.List;

public interface TheatreService {
    TheatreResponse create(TheatreRequest request);
    TheatreResponse update(Long id, TheatreRequest request);
    void delete(Long id);
    TheatreResponse getById(Long id);
    List<TheatreResponse> getAll();
    List<String> getAllCities();
    List<TheatreResponse> getByCity(String city);
}
