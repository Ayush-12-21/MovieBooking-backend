package com.movieticket.booking.service.impl;

import com.movieticket.booking.client.MovieServiceClient;
import com.movieticket.booking.dto.*;
import com.movieticket.booking.entity.Booking;
import com.movieticket.booking.entity.BookedSeat;
import com.movieticket.booking.kafka.BookingEventProducer;
import com.movieticket.booking.repository.BookedSeatRepository;
import com.movieticket.booking.repository.BookingRepository;
import com.movieticket.booking.service.BookingService;
import com.movieticket.booking.service.SeatLockService;
import com.movieticket.common.constants.BookingStatus;
import com.movieticket.common.constants.Role;
import com.movieticket.common.event.BookingCancelledEvent;
import com.movieticket.common.event.BookingCreatedEvent;
import com.movieticket.common.event.PaymentSuccessfulEvent;
import com.movieticket.common.exception.BadRequestException;
import com.movieticket.common.exception.ForbiddenException;
import com.movieticket.common.exception.ResourceNotFoundException;
import com.movieticket.common.exception.SeatUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class BookingServiceImpl implements BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingServiceImpl.class);

    /** Simple per-seat-type price multiplier applied on top of the show's base price. */
    private static final Map<String, BigDecimal> TYPE_MULTIPLIER = Map.of(
            "SILVER", BigDecimal.valueOf(1.0),
            "GOLD", BigDecimal.valueOf(1.5),
            "PLATINUM", BigDecimal.valueOf(2.0)
    );

    private final BookingRepository bookingRepository;
    private final BookedSeatRepository bookedSeatRepository;
    private final SeatLockService seatLockService;
    private final MovieServiceClient movieServiceClient;
    private final BookingEventProducer eventProducer;

    public BookingServiceImpl(BookingRepository bookingRepository,
                               BookedSeatRepository bookedSeatRepository,
                               SeatLockService seatLockService,
                               MovieServiceClient movieServiceClient,
                               BookingEventProducer eventProducer) {
        this.bookingRepository = bookingRepository;
        this.bookedSeatRepository = bookedSeatRepository;
        this.seatLockService = seatLockService;
        this.movieServiceClient = movieServiceClient;
        this.eventProducer = eventProducer;
    }

    @Override
    public LockSeatsResponse lockSeats(LockSeatsRequest request, Long userId) {
        ShowInfo show = movieServiceClient.getShow(request.getShowId());
        if (show == null) {
            throw new ResourceNotFoundException("Show not found with id " + request.getShowId());
        }

        List<SeatInfo> layout = movieServiceClient.getSeatLayout(request.getShowId());
        Set<Long> validSeatIds = layout.stream().map(SeatInfo::getId).collect(java.util.stream.Collectors.toSet());
        for (Long seatId : request.getSeatIds()) {
            if (!validSeatIds.contains(seatId)) {
                throw new BadRequestException("Seat " + seatId + " does not belong to show " + request.getShowId());
            }
        }

        List<Long> alreadyConfirmed = bookedSeatRepository.findConfirmedSeatIds(request.getShowId(), request.getSeatIds());
        if (!alreadyConfirmed.isEmpty()) {
            throw new SeatUnavailableException("Seats already booked: " + alreadyConfirmed);
        }

        seatLockService.lockSeats(request.getShowId(), request.getSeatIds(), userId);
        return new LockSeatsResponse(request.getShowId(), request.getSeatIds(), 300);
    }

    @Override
    @Transactional
    public BookingResponse createBooking(BookingRequest request, Long userId) {
        ShowInfo show = movieServiceClient.getShow(request.getShowId());
        if (show == null) {
            throw new ResourceNotFoundException("Show not found with id " + request.getShowId());
        }

        // Ensure every requested seat is currently locked by THIS user (i.e. lock-seats was called first).
        for (Long seatId : request.getSeatIds()) {
            if (seatLockService.isLockedByOther(request.getShowId(), seatId, userId)) {
                throw new SeatUnavailableException("Seat " + seatId + " is locked by another user");
            }
        }
        // Auto-lock any seat not yet locked (defensive; normally the client already called /lock-seats)
        seatLockService.lockSeats(request.getShowId(), request.getSeatIds(), userId);

        List<SeatInfo> layout = movieServiceClient.getSeatLayout(request.getShowId());
        Map<Long, SeatInfo> seatById = layout.stream().collect(java.util.stream.Collectors.toMap(SeatInfo::getId, s -> s));

        BigDecimal total = BigDecimal.ZERO;
        for (Long seatId : request.getSeatIds()) {
            SeatInfo seat = seatById.get(seatId);
            if (seat == null) {
                throw new BadRequestException("Seat " + seatId + " does not belong to show " + request.getShowId());
            }
            BigDecimal multiplier = TYPE_MULTIPLIER.getOrDefault(seat.getType(), BigDecimal.ONE);
            total = total.add(BigDecimal.valueOf(show.getBasePrice()).multiply(multiplier));
        }
        total = total.setScale(2, RoundingMode.HALF_UP);

        Booking booking = new Booking(userId, request.getShowId(), total);
        request.getSeatIds().forEach(booking::addSeat);
        Booking saved = bookingRepository.save(booking);

        log.info("Booking created: id={}, userId={}, showId={}, total={}", saved.getId(), userId, request.getShowId(), total);

        eventProducer.publishBookingCreated(new BookingCreatedEvent(
                saved.getId(), userId, request.getShowId(), request.getSeatIds(), total));

        return toResponse(saved);
    }

    @Override
    @Transactional
    public BookingResponse cancelBooking(Long bookingId, Long userId, String role) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id " + bookingId));

        assertOwnerOrAdmin(booking, userId, role);

        if (booking.getStatus() == BookingStatus.CANCELLED || booking.getStatus() == BookingStatus.EXPIRED) {
            throw new BadRequestException("Booking is already " + booking.getStatus());
        }

        booking.setStatus(BookingStatus.CANCELLED);
        Booking saved = bookingRepository.save(booking);

        List<Long> seatIds = saved.getBookedSeats().stream().map(BookedSeat::getSeatId).toList();
        seatLockService.releaseSeats(saved.getShowId(), seatIds);

        eventProducer.publishBookingCancelled(new BookingCancelledEvent(saved.getId(), saved.getUserId(), "Cancelled by user"));
        log.info("Booking cancelled: id={}", bookingId);

        return toResponse(saved);
    }

    @Override
    public BookingResponse getBooking(Long bookingId, Long userId, String role) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id " + bookingId));
        assertOwnerOrAdmin(booking, userId, role);
        return toResponse(booking);
    }

    @Override
    public List<BookingResponse> getHistory(Long userId) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId).stream().map(this::toResponse).toList();
    }

    @Override
    public BookingResponse getBookingInternal(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id " + bookingId));
        return toResponse(booking);
    }

    @Override
    @Transactional
    public BookingResponse confirmBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id " + bookingId));

        if (booking.getStatus() != BookingStatus.PENDING_PAYMENT) {
            throw new BadRequestException("Booking " + bookingId + " is not awaiting payment (status=" + booking.getStatus() + ")");
        }

        booking.setStatus(BookingStatus.CONFIRMED);
        Booking saved = bookingRepository.save(booking);

        // Seat is now permanently reserved via booked_seats; the temporary Redis lock is no longer needed.
        List<Long> seatIds = saved.getBookedSeats().stream().map(BookedSeat::getSeatId).toList();
        seatLockService.releaseSeats(saved.getShowId(), seatIds);

        eventProducer.publishPaymentSuccessful(new PaymentSuccessfulEvent(
                saved.getId(), saved.getUserId(), null, saved.getTotalAmount(), null, null));
        log.info("Booking confirmed: id={}", bookingId);

        return toResponse(saved);
    }

    @Override
    @Transactional
    public BookingResponse failBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id " + bookingId));

        booking.setStatus(BookingStatus.CANCELLED);
        Booking saved = bookingRepository.save(booking);

        List<Long> seatIds = saved.getBookedSeats().stream().map(BookedSeat::getSeatId).toList();
        seatLockService.releaseSeats(saved.getShowId(), seatIds);

        eventProducer.publishBookingCancelled(new BookingCancelledEvent(saved.getId(), saved.getUserId(), "Payment failed"));
        log.info("Booking cancelled due to payment failure: id={}", bookingId);

        return toResponse(saved);
    }

    private void assertOwnerOrAdmin(Booking booking, Long userId, String role) {
        boolean isAdmin = Role.ADMIN.name().equalsIgnoreCase(role);
        if (!isAdmin && !booking.getUserId().equals(userId)) {
            throw new ForbiddenException("You do not have access to this booking");
        }
    }

    private BookingResponse toResponse(Booking booking) {
        List<Long> seatIds = booking.getBookedSeats().stream().map(BookedSeat::getSeatId).toList();
        return new BookingResponse(
                booking.getId(), booking.getUserId(), booking.getShowId(),
                booking.getStatus().name(), booking.getTotalAmount(), seatIds, booking.getCreatedAt());
    }
}
