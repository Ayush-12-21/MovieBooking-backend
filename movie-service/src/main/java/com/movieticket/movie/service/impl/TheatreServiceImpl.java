package com.movieticket.movie.service.impl;

import com.movieticket.common.exception.ResourceNotFoundException;
import com.movieticket.movie.config.RedisCacheConfig;
import com.movieticket.movie.dto.TheatreRequest;
import com.movieticket.movie.dto.TheatreResponse;
import com.movieticket.movie.entity.Theatre;
import com.movieticket.movie.repository.TheatreRepository;
import com.movieticket.movie.service.TheatreService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TheatreServiceImpl implements TheatreService {

    private static final Logger log = LoggerFactory.getLogger(TheatreServiceImpl.class);
    private final TheatreRepository theatreRepository;

    public TheatreServiceImpl(TheatreRepository theatreRepository) {
        this.theatreRepository = theatreRepository;
    }

    @Override
    @Transactional
    @CacheEvict(value = RedisCacheConfig.THEATRES_CACHE, allEntries = true)
    public TheatreResponse create(TheatreRequest request) {
        Theatre theatre = new Theatre(request.getName(), request.getCity());
        Theatre saved = theatreRepository.save(theatre);
        log.info("Theatre created: id={}, name={}, city={}", saved.getId(), saved.getName(), saved.getCity());
        return toResponse(saved);
    }

    @Override
    @Transactional
    @CacheEvict(value = RedisCacheConfig.THEATRES_CACHE, allEntries = true)
    public TheatreResponse update(Long id, TheatreRequest request) {
        Theatre theatre = theatreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Theatre not found with id " + id));
        theatre.setName(request.getName());
        theatre.setCity(request.getCity());
        return toResponse(theatreRepository.save(theatre));
    }

    @Override
    @Transactional
    @CacheEvict(value = RedisCacheConfig.THEATRES_CACHE, allEntries = true)
    public void delete(Long id) {
        if (!theatreRepository.existsById(id)) {
            throw new ResourceNotFoundException("Theatre not found with id " + id);
        }
        theatreRepository.deleteById(id);
        log.info("Theatre deleted: id={}", id);
    }

    @Override
    public TheatreResponse getById(Long id) {
        Theatre theatre = theatreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Theatre not found with id " + id));
        return toResponse(theatre);
    }

    @Override
    @Cacheable(value = RedisCacheConfig.THEATRES_CACHE)
    public List<TheatreResponse> getAll() {
        return theatreRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public List<String> getAllCities() {
        return theatreRepository.findAll().stream()
                .map(Theatre::getCity)
                .distinct()
                .sorted()
                .toList();
    }

    @Override
    public List<TheatreResponse> getByCity(String city) {
        return theatreRepository.findByCityIgnoreCase(city).stream().map(this::toResponse).toList();
    }

    private TheatreResponse toResponse(Theatre theatre) {
        return new TheatreResponse(theatre.getId(), theatre.getName(), theatre.getCity());
    }
}
