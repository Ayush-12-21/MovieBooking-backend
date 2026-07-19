package com.movieticket.movie.service;

import com.movieticket.movie.dto.ScreenRequest;
import com.movieticket.movie.dto.ScreenResponse;

import java.util.List;

public interface ScreenService {
    ScreenResponse create(ScreenRequest request);
    void delete(Long id);
    ScreenResponse getById(Long id);
    List<ScreenResponse> getByTheatre(Long theatreId);
}
