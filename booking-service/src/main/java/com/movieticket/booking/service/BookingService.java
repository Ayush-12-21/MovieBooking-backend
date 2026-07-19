package com.movieticket.booking.service;

import com.movieticket.booking.dto.BookingRequest;
import com.movieticket.booking.dto.BookingResponse;
import com.movieticket.booking.dto.LockSeatsRequest;
import com.movieticket.booking.dto.LockSeatsResponse;

import java.util.List;

public interface BookingService {
    LockSeatsResponse lockSeats(LockSeatsRequest request, Long userId);
    BookingResponse createBooking(BookingRequest request, Long userId);
    BookingResponse cancelBooking(Long bookingId, Long userId, String role);
    BookingResponse getBooking(Long bookingId, Long userId, String role);
    List<BookingResponse> getHistory(Long userId);

    /** Internal lookup (no ownership check) used by Payment Service to verify booking details before charging. */
    BookingResponse getBookingInternal(Long bookingId);

    /** Called internally by Payment Service after a successful payment. */
    BookingResponse confirmBooking(Long bookingId);

    /** Called internally by Payment Service when a payment attempt fails. */
    BookingResponse failBooking(Long bookingId);
}
