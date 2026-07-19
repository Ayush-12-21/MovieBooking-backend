package com.movieticket.movie.service;

import com.movieticket.movie.dto.ShowRequest;
import com.movieticket.movie.dto.ShowResponse;

import java.util.List;

public interface ShowService {
    ShowResponse create(ShowRequest request);
    void delete(Long id);
    ShowResponse getById(Long id);
    List<ShowResponse> getByMovie(Long movieId);
}
