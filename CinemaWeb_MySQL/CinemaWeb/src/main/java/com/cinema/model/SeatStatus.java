package com.cinema.model;

/** Trạng thái ghế. */
public enum SeatStatus {
    AVAILABLE("Còn trống"),
    BOOKED("Đã đặt");

    private final String displayName;

    SeatStatus(String displayName) { this.displayName = displayName; }

    public String getDisplayName() { return displayName; }
}
