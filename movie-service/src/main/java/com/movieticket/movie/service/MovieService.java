package com.movieticket.movie.service;

import com.movieticket.movie.dto.MovieRequest;
import com.movieticket.movie.dto.MovieResponse;

import java.util.List;

public interface MovieService {
    MovieResponse create(MovieRequest request);
    MovieResponse update(Long id, MovieRequest request);
    void delete(Long id);
    MovieResponse getById(Long id);
    List<MovieResponse> getAll();
}
