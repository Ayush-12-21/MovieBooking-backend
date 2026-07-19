package com.movieticket.movie.service.impl;

import com.movieticket.common.exception.ResourceNotFoundException;
import com.movieticket.movie.dto.ScreenRequest;
import com.movieticket.movie.dto.ScreenResponse;
import com.movieticket.movie.entity.Screen;
import com.movieticket.movie.entity.Theatre;
import com.movieticket.movie.repository.ScreenRepository;
import com.movieticket.movie.repository.TheatreRepository;
import com.movieticket.movie.service.ScreenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ScreenServiceImpl implements ScreenService {

    private static final Logger log = LoggerFactory.getLogger(ScreenServiceImpl.class);
    private final ScreenRepository screenRepository;
    private final TheatreRepository theatreRepository;

    public ScreenServiceImpl(ScreenRepository screenRepository, TheatreRepository theatreRepository) {
        this.screenRepository = screenRepository;
        this.theatreRepository = theatreRepository;
    }

    @Override
    @Transactional
    public ScreenResponse create(ScreenRequest request) {
        Theatre theatre = theatreRepository.findById(request.getTheatreId())
                .orElseThrow(() -> new ResourceNotFoundException("Theatre not found with id " + request.getTheatreId()));
        Screen screen = new Screen(request.getName(), theatre);
        Screen saved = screenRepository.save(screen);
        log.info("Screen created: id={}, theatreId={}", saved.getId(), theatre.getId());
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!screenRepository.existsById(id)) {
            throw new ResourceNotFoundException("Screen not found with id " + id);
        }
        screenRepository.deleteById(id);
    }

    @Override
    public ScreenResponse getById(Long id) {
        Screen screen = screenRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Screen not found with id " + id));
        return toResponse(screen);
    }

    @Override
    public List<ScreenResponse> getByTheatre(Long theatreId) {
        return screenRepository.findByTheatreId(theatreId).stream().map(this::toResponse).toList();
    }

    private ScreenResponse toResponse(Screen screen) {
        return new ScreenResponse(screen.getId(), screen.getName(), screen.getTheatre().getId(), screen.getTheatre().getName());
    }
}
