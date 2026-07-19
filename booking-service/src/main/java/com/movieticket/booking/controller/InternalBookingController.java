package com.movieticket.booking.controller;

import com.movieticket.booking.dto.BookingResponse;
import com.movieticket.booking.service.BookingService;
import com.movieticket.common.dto.ApiResponse;
import org.springframework.web.bind.annotation.*;

/**
 * Internal, service-to-service endpoints. NOT exposed through the API Gateway
 * routes - only reachable on the internal Docker network by Payment Service,
 * which calls these after processing (or failing) a payment.
 */
@RestController
@RequestMapping("/internal/bookings")
public class InternalBookingController {

    private final BookingService bookingService;

    public InternalBookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/{id}")
    public ApiResponse<BookingResponse> get(@PathVariable Long id) {
        return ApiResponse.success(bookingService.getBookingInternal(id));
    }

    @PutMapping("/{id}/confirm")
    public ApiResponse<BookingResponse> confirm(@PathVariable Long id) {
        return ApiResponse.success("Booking confirmed", bookingService.confirmBooking(id));
    }

    @PutMapping("/{id}/fail")
    public ApiResponse<BookingResponse> fail(@PathVariable Long id) {
        return ApiResponse.success("Booking marked failed", bookingService.failBooking(id));
    }
}
