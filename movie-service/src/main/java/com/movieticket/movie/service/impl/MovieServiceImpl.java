package com.movieticket.movie.service.impl;

import com.movieticket.common.exception.ResourceNotFoundException;
import com.movieticket.movie.config.RedisCacheConfig;
import com.movieticket.movie.dto.MovieRequest;
import com.movieticket.movie.dto.MovieResponse;
import com.movieticket.movie.entity.Movie;
import com.movieticket.movie.repository.MovieRepository;
import com.movieticket.movie.service.MovieService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MovieServiceImpl implements MovieService {

    private static final Logger log = LoggerFactory.getLogger(MovieServiceImpl.class);
    private final MovieRepository movieRepository;

    public MovieServiceImpl(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @Override
    @Transactional
    @CacheEvict(value = RedisCacheConfig.MOVIES_CACHE, allEntries = true)
    public MovieResponse create(MovieRequest request) {
        Movie movie = new Movie(request.getTitle(), request.getDuration(), request.getLanguage(), request.getGenre());
        Movie saved = movieRepository.save(movie);
        log.info("Movie created: id={}, title={}", saved.getId(), saved.getTitle());
        return toResponse(saved);
    }

    @Override
    @Transactional
    @CacheEvict(value = {RedisCacheConfig.MOVIES_CACHE, RedisCacheConfig.MOVIE_CACHE}, allEntries = true)
    public MovieResponse update(Long id, MovieRequest request) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id " + id));
        movie.setTitle(request.getTitle());
        movie.setDuration(request.getDuration());
        movie.setLanguage(request.getLanguage());
        movie.setGenre(request.getGenre());
        return toResponse(movieRepository.save(movie));
    }

    @Override
    @Transactional
    @CacheEvict(value = {RedisCacheConfig.MOVIES_CACHE, RedisCacheConfig.MOVIE_CACHE}, allEntries = true)
    public void delete(Long id) {
        if (!movieRepository.existsById(id)) {
            throw new ResourceNotFoundException("Movie not found with id " + id);
        }
        movieRepository.deleteById(id);
        log.info("Movie deleted: id={}", id);
    }

    @Override
    @Cacheable(value = RedisCacheConfig.MOVIE_CACHE, key = "#id")
    public MovieResponse getById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id " + id));
        return toResponse(movie);
    }

    @Override
    @Cacheable(value = RedisCacheConfig.MOVIES_CACHE)
    public List<MovieResponse> getAll() {
        return movieRepository.findAll().stream().map(this::toResponse).toList();
    }

    private MovieResponse toResponse(Movie movie) {
        return new MovieResponse(movie.getId(), movie.getTitle(), movie.getDuration(), movie.getLanguage(), movie.getGenre());
    }
}
