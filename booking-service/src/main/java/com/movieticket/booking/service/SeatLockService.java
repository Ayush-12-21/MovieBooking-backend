package com.movieticket.booking.service;

import java.util.List;

public interface SeatLockService {
    /** Attempts to lock every seat; if ANY seat is already locked/booked, none are locked (all-or-nothing). */
    void lockSeats(Long showId, List<Long> seatIds, Long userId);

    /** Releases the given seats' locks (used on cancel, payment failure, or expiry cleanup). */
    void releaseSeats(Long showId, List<Long> seatIds);

    boolean isLockedByOther(Long showId, Long seatId, Long userId);
}
