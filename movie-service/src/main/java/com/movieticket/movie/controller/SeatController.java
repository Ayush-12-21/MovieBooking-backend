package com.movieticket.movie.controller;

import com.movieticket.common.dto.ApiResponse;
import com.movieticket.movie.dto.BulkSeatRequest;
import com.movieticket.movie.dto.SeatResponse;
import com.movieticket.movie.service.SeatService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SeatController {

    private final SeatService seatService;

    public SeatController(SeatService seatService) {
        this.seatService = seatService;
    }

    /** Required by spec: GET /seats/{showId} - static seat layout for the show's screen. */
    @GetMapping("/seats/{showId}")
    public ResponseEntity<ApiResponse<List<SeatResponse>>> getSeatLayout(@PathVariable Long showId) {
        return ResponseEntity.ok(ApiResponse.success(seatService.getSeatLayoutForShow(showId)));
    }

    @PostMapping("/seats/screen/{screenId}")
    public ResponseEntity<ApiResponse<List<SeatResponse>>> createBulk(
            @PathVariable Long screenId, @Valid @RequestBody BulkSeatRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Seats created", seatService.createBulkForScreen(screenId, request)));
    }
}
