package com.movieticket.movie.service;

import com.movieticket.movie.dto.BulkSeatRequest;
import com.movieticket.movie.dto.SeatResponse;

import java.util.List;

public interface SeatService {
    List<SeatResponse> createBulkForScreen(Long screenId, BulkSeatRequest request);
    List<SeatResponse> getSeatLayoutForShow(Long showId);
}
