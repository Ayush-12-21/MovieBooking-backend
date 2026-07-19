package com.movieticket.booking.service.impl;

import com.movieticket.booking.service.SeatLockService;
import com.movieticket.common.exception.SeatUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Seat locking backed by Redis. Key pattern: seat:{showId}:{seatId} -> userId,
 * TTL = 300 seconds (5 minutes) so an abandoned lock releases itself
 * automatically without any cleanup job needed.
 *
 * Locking is done seat-by-seat using SETNX-equivalent (setIfAbsent) semantics
 * so two users racing for the same seat can never both succeed. If any seat
 * in the batch is unavailable, every seat successfully locked in this call is
 * rolled back so the request is all-or-nothing.
 */
@Service
public class SeatLockServiceImpl implements SeatLockService {

    private static final Logger log = LoggerFactory.getLogger(SeatLockServiceImpl.class);

    private final RedisTemplate<String, String> redisTemplate;

    @Value("${seat-lock.ttl-seconds:300}")
    private long ttlSeconds;

    public SeatLockServiceImpl(@Qualifier("seatLockRedisTemplate") RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    private String key(Long showId, Long seatId) {
        return "seat:" + showId + ":" + seatId;
    }

    @Override
    public void lockSeats(Long showId, List<Long> seatIds, Long userId) {
        List<Long> lockedSoFar = new ArrayList<>();
        try {
            for (Long seatId : seatIds) {
                String key = key(showId, seatId);
                Boolean acquired = redisTemplate.opsForValue()
                        .setIfAbsent(key, String.valueOf(userId), Duration.ofSeconds(ttlSeconds));
                if (Boolean.TRUE.equals(acquired)) {
                    lockedSoFar.add(seatId);
                } else {
                    throw new SeatUnavailableException("Seat " + seatId + " is already locked or booked");
                }
            }
            log.info("Locked seats {} for showId={} userId={}", seatIds, showId, userId);
        } catch (SeatUnavailableException ex) {
            // Roll back any seats we managed to lock in this same request
            releaseSeats(showId, lockedSoFar);
            throw ex;
        }
    }

    @Override
    public void releaseSeats(Long showId, List<Long> seatIds) {
        for (Long seatId : seatIds) {
            redisTemplate.delete(key(showId, seatId));
        }
        log.info("Released seat locks {} for showId={}", seatIds, showId);
    }

    @Override
    public boolean isLockedByOther(Long showId, Long seatId, Long userId) {
        String value = redisTemplate.opsForValue().get(key(showId, seatId));
        return value != null && !value.equals(String.valueOf(userId));
    }
}
