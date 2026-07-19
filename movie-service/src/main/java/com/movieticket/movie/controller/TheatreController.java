package com.movieticket.movie.controller;

import com.movieticket.common.dto.ApiResponse;
import com.movieticket.movie.dto.TheatreRequest;
import com.movieticket.movie.dto.TheatreResponse;
import com.movieticket.movie.service.TheatreService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/theatres")
public class TheatreController {

    private final TheatreService theatreService;

    public TheatreController(TheatreService theatreService) {
        this.theatreService = theatreService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TheatreResponse>>> getAll(@RequestParam(required = false) String city) {
        List<TheatreResponse> theatres = (city == null || city.isBlank())
                ? theatreService.getAll()
                : theatreService.getByCity(city);
        return ResponseEntity.ok(ApiResponse.success(theatres));
    }

    @GetMapping("/cities")
    public ResponseEntity<ApiResponse<List<String>>> getCities() {
        return ResponseEntity.ok(ApiResponse.success(theatreService.getAllCities()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TheatreResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(theatreService.getById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TheatreResponse>> create(@Valid @RequestBody TheatreRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Theatre created", theatreService.create(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TheatreResponse>> update(@PathVariable Long id, @Valid @RequestBody TheatreRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Theatre updated", theatreService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        theatreService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Theatre deleted", null));
    }
}
