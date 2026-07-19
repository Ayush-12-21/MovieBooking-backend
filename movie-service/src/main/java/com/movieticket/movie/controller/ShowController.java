package com.movieticket.movie.controller;

import com.movieticket.common.dto.ApiResponse;
import com.movieticket.movie.dto.ShowRequest;
import com.movieticket.movie.dto.ShowResponse;
import com.movieticket.movie.service.ShowService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ShowController {

    private final ShowService showService;

    public ShowController(ShowService showService) {
        this.showService = showService;
    }

    /** Required by spec: GET /shows/{movieId} - all shows for a given movie. */
    @GetMapping("/shows/{movieId}")
    public ResponseEntity<ApiResponse<List<ShowResponse>>> getByMovie(@PathVariable Long movieId) {
        return ResponseEntity.ok(ApiResponse.success(showService.getByMovie(movieId)));
    }

    @GetMapping("/shows/detail/{id}")
    public ResponseEntity<ApiResponse<ShowResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(showService.getById(id)));
    }

    @PostMapping("/shows")
    public ResponseEntity<ApiResponse<ShowResponse>> create(@Valid @RequestBody ShowRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Show created", showService.create(request)));
    }

    @DeleteMapping("/shows/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        showService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Show deleted", null));
    }
}
