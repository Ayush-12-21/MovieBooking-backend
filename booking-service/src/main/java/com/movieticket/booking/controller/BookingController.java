package com.movieticket.booking.controller;

import com.movieticket.booking.dto.*;
import com.movieticket.booking.service.BookingService;
import com.movieticket.common.dto.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/lock-seats")
    public ResponseEntity<ApiResponse<LockSeatsResponse>> lockSeats(
            @Valid @RequestBody LockSeatsRequest request,
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(ApiResponse.success("Seats locked for 5 minutes", bookingService.lockSeats(request, userId)));
    }

    @PostMapping("/book")
    public ResponseEntity<ApiResponse<BookingResponse>> book(
            @Valid @RequestBody BookingRequest request,
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Booking created, proceed to payment", bookingService.createBooking(request, userId)));
    }

    @PostMapping("/cancel")
    public ResponseEntity<ApiResponse<BookingResponse>> cancel(
            @Valid @RequestBody CancelBookingRequest request,
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader(value = "X-User-Role", required = false) String role) {
        return ResponseEntity.ok(ApiResponse.success("Booking cancelled", bookingService.cancelBooking(request.getBookingId(), userId, role)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingResponse>> getById(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader(value = "X-User-Role", required = false) String role) {
        return ResponseEntity.ok(ApiResponse.success(bookingService.getBooking(id, userId, role)));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> history(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(ApiResponse.success(bookingService.getHistory(userId)));
    }
}
