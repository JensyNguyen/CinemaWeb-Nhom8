package com.cinema.model;

/** Trạng thái phim. */
public enum MovieStatus {
    SHOWING("Đang chiếu"),
    STOPPED("Ngừng chiếu");

    private final String displayName;

    MovieStatus(String displayName) { this.displayName = displayName; }

    public String getDisplayName() { return displayName; }
}
