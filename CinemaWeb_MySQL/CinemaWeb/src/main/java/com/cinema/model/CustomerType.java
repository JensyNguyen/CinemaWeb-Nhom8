package com.cinema.model;

/** Loại khách hàng. */
public enum CustomerType {
    NORMAL("Khách thường"),
    STUDENT("Sinh viên"),
    VIP("Thành viên VIP");

    private final String displayName;

    CustomerType(String displayName) { this.displayName = displayName; }

    public String getDisplayName() { return displayName; }
}
