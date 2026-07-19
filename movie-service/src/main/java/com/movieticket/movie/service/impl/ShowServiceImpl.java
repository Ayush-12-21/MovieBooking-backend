package com.movieticket.movie.service.impl;

import com.movieticket.common.exception.BadRequestException;
import com.movieticket.common.exception.ResourceNotFoundException;
import com.movieticket.movie.config.RedisCacheConfig;
import com.movieticket.movie.dto.ShowRequest;
import com.movieticket.movie.dto.ShowResponse;
import com.movieticket.movie.entity.Movie;
import com.movieticket.movie.entity.Screen;
import com.movieticket.movie.entity.Show;
import com.movieticket.movie.repository.MovieRepository;
import com.movieticket.movie.repository.ScreenRepository;
import com.movieticket.movie.repository.ShowRepository;
import com.movieticket.movie.service.ShowService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ShowServiceImpl implements ShowService {

    private static final Logger log = LoggerFactory.getLogger(ShowServiceImpl.class);

    private final ShowRepository showRepository;
    private final MovieRepository movieRepository;
    private final ScreenRepository screenRepository;

    public ShowServiceImpl(ShowRepository showRepository, MovieRepository movieRepository, ScreenRepository screenRepository) {
        this.showRepository = showRepository;
        this.movieRepository = movieRepository;
        this.screenRepository = screenRepository;
    }

    @Override
    @Transactional
    @CacheEvict(value = RedisCacheConfig.SHOWS_CACHE, allEntries = true)
    public ShowResponse create(ShowRequest request) {
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new BadRequestException("endTime must be after startTime");
        }
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id " + request.getMovieId()));
        Screen screen = screenRepository.findById(request.getScreenId())
                .orElseThrow(() -> new ResourceNotFoundException("Screen not found with id " + request.getScreenId()));

        Double price = request.getBasePrice() != null ? request.getBasePrice() : 200.0;
        Show show = new Show(movie, screen, request.getStartTime(), request.getEndTime(), price);
        Show saved = showRepository.save(show);
        log.info("Show created: id={}, movieId={}, screenId={}", saved.getId(), movie.getId(), screen.getId());
        return toResponse(saved);
    }

    @Override
    @Transactional
    @CacheEvict(value = RedisCacheConfig.SHOWS_CACHE, allEntries = true)
    public void delete(Long id) {
        if (!showRepository.existsById(id)) {
            throw new ResourceNotFoundException("Show not found with id " + id);
        }
        showRepository.deleteById(id);
    }

    @Override
    public ShowResponse getById(Long id) {
        Show show = showRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Show not found with id " + id));
        return toResponse(show);
    }

    @Override
    @Cacheable(value = RedisCacheConfig.SHOWS_CACHE, key = "#movieId")
    public List<ShowResponse> getByMovie(Long movieId) {
        return showRepository.findByMovieId(movieId).stream().map(this::toResponse).toList();
    }

    private ShowResponse toResponse(Show show) {
        Screen screen = show.getScreen();
        return new ShowResponse(
                show.getId(),
                show.getMovie().getId(),
                show.getMovie().getTitle(),
                screen.getId(),
                screen.getName(),
                screen.getTheatre().getId(),
                screen.getTheatre().getName(),
                screen.getTheatre().getCity(),
                show.getStartTime(),
                show.getEndTime(),
                show.getBasePrice()
        );
    }
}
