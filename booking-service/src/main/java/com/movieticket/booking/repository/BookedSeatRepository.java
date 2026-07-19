package com.movieticket.booking.repository;

import com.movieticket.booking.entity.BookedSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookedSeatRepository extends JpaRepository<BookedSeat, Long> {

    @Query("SELECT bs.seatId FROM BookedSeat bs WHERE bs.booking.showId = :showId " +
           "AND bs.booking.status = com.movieticket.common.constants.BookingStatus.CONFIRMED " +
           "AND bs.seatId IN :seatIds")
    List<Long> findConfirmedSeatIds(@Param("showId") Long showId, @Param("seatIds") List<Long> seatIds);
}
