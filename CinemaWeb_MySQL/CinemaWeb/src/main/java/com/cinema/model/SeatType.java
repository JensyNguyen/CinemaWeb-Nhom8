package com.cinema.model;

/** Loại ghế kèm phụ phí so với ghế thường. */
public enum SeatType {
    NORMAL("Ghế thường", 0),
    VIP("Ghế VIP", 20000),
    DOUBLE("Ghế đôi", 30000);

    private final String displayName;
    private final double surcharge;

    SeatType(String displayName, double surcharge) {
        this.displayName = displayName;
        this.surcharge = surcharge;
    }

    public String getDisplayName() { return displayName; }
    public double getSurcharge() { return surcharge; }
}
