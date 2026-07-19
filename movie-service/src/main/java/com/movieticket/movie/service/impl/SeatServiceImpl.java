package com.movieticket.movie.service.impl;

import com.movieticket.common.constants.SeatType;
import com.movieticket.common.exception.ResourceNotFoundException;
import com.movieticket.movie.dto.BulkSeatRequest;
import com.movieticket.movie.dto.SeatRequest;
import com.movieticket.movie.dto.SeatResponse;
import com.movieticket.movie.entity.Screen;
import com.movieticket.movie.entity.Seat;
import com.movieticket.movie.entity.Show;
import com.movieticket.movie.repository.ScreenRepository;
import com.movieticket.movie.repository.SeatRepository;
import com.movieticket.movie.repository.ShowRepository;
import com.movieticket.movie.service.SeatService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SeatServiceImpl implements SeatService {

    private static final Logger log = LoggerFactory.getLogger(SeatServiceImpl.class);

    private final SeatRepository seatRepository;
    private final ScreenRepository screenRepository;
    private final ShowRepository showRepository;

    public SeatServiceImpl(SeatRepository seatRepository, ScreenRepository screenRepository, ShowRepository showRepository) {
        this.seatRepository = seatRepository;
        this.screenRepository = screenRepository;
        this.showRepository = showRepository;
    }

    @Override
    @Transactional
    public List<SeatResponse> createBulkForScreen(Long screenId, BulkSeatRequest request) {
        Screen screen = screenRepository.findById(screenId)
                .orElseThrow(() -> new ResourceNotFoundException("Screen not found with id " + screenId));

        List<Seat> seats = request.getSeats().stream()
                .map(req -> new Seat(screen, req.getSeatNumber(), req.getType()))
                .toList();

        List<Seat> saved = seatRepository.saveAll(seats);
        log.info("Created {} seats for screenId={}", saved.size(), screenId);
        return saved.stream().map(this::toResponse).toList();
    }

    @Override
    public List<SeatResponse> getSeatLayoutForShow(Long showId) {
        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new ResourceNotFoundException("Show not found with id " + showId));
        return seatRepository.findByScreenId(show.getScreen().getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    private SeatResponse toResponse(Seat seat) {
        SeatType type = seat.getType();
        return new SeatResponse(seat.getId(), seat.getSeatNumber(), type);
    }
}
