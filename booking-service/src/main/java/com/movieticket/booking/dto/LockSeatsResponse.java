package com.movieticket.booking.dto;

import java.util.List;

public class LockSeatsResponse {
    private Long showId;
    private List<Long> lockedSeatIds;
    private int lockDurationSeconds;

    public LockSeatsResponse() {
    }

    public LockSeatsResponse(Long showId, List<Long> lockedSeatIds, int lockDurationSeconds) {
        this.showId = showId;
        this.lockedSeatIds = lockedSeatIds;
        this.lockDurationSeconds = lockDurationSeconds;
    }

    public Long getShowId() { return showId; }
    public void setShowId(Long showId) { this.showId = showId; }
    public List<Long> getLockedSeatIds() { return lockedSeatIds; }
    public void setLockedSeatIds(List<Long> lockedSeatIds) { this.lockedSeatIds = lockedSeatIds; }
    public int getLockDurationSeconds() { return lockDurationSeconds; }
    public void setLockDurationSeconds(int lockDurationSeconds) { this.lockDurationSeconds = lockDurationSeconds; }
}
