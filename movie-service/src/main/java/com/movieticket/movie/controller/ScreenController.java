package com.movieticket.movie.controller;

import com.movieticket.common.dto.ApiResponse;
import com.movieticket.movie.dto.ScreenRequest;
import com.movieticket.movie.dto.ScreenResponse;
import com.movieticket.movie.service.ScreenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/screens")
public class ScreenController {

    private final ScreenService screenService;

    public ScreenController(ScreenService screenService) {
        this.screenService = screenService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ScreenResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(screenService.getById(id)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ScreenResponse>>> getByTheatre(@RequestParam Long theatreId) {
        return ResponseEntity.ok(ApiResponse.success(screenService.getByTheatre(theatreId)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ScreenResponse>> create(@Valid @RequestBody ScreenRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Screen created", screenService.create(request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        screenService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Screen deleted", null));
    }
}
