package com.movieticket.booking.scheduler;

import com.movieticket.booking.entity.Booking;
import com.movieticket.booking.entity.BookedSeat;
import com.movieticket.booking.repository.BookingRepository;
import com.movieticket.booking.service.SeatLockService;
import com.movieticket.common.constants.BookingStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * The individual seat lock keys in Redis expire on their own (TTL = 300s),
 * so no cleanup is needed for those. This job instead sweeps Booking rows
 * that have been sitting in PENDING_PAYMENT for longer than the lock window
 * (meaning the user never completed payment) and marks them EXPIRED, so they
 * stop showing up as "in progress" in booking history.
 */
@Component
public class ExpiredBookingCleanupJob {

    private static final Logger log = LoggerFactory.getLogger(ExpiredBookingCleanupJob.class);
    private static final int EXPIRY_MINUTES = 5;

    private final BookingRepository bookingRepository;
    private final SeatLockService seatLockService;

    public ExpiredBookingCleanupJob(BookingRepository bookingRepository, SeatLockService seatLockService) {
        this.bookingRepository = bookingRepository;
        this.seatLockService = seatLockService;
    }

    @Scheduled(fixedDelayString = "${seat-lock.cleanup-interval-ms:60000}")
    @Transactional
    public void expireStaleBookings() {
        Instant threshold = Instant.now().minus(EXPIRY_MINUTES, ChronoUnit.MINUTES);
        List<Booking> stale = bookingRepository.findByStatusAndCreatedAtBefore(BookingStatus.PENDING_PAYMENT, threshold);

        if (stale.isEmpty()) {
            return;
        }

        for (Booking booking : stale) {
            booking.setStatus(BookingStatus.EXPIRED);
            bookingRepository.save(booking);
            List<Long> seatIds = booking.getBookedSeats().stream().map(BookedSeat::getSeatId).toList();
            seatLockService.releaseSeats(booking.getShowId(), seatIds);
            log.info("Expired stale booking id={} (created at {})", booking.getId(), booking.getCreatedAt());
        }
    }
}
