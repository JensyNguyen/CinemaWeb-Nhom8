package com.cinema.service.pricing;

/** Interface mô tả chính sách tính giá vé theo loại khách hàng. */
public interface TicketPricePolicy {
    String getName();

    /** Tỉ lệ giảm giá, từ 0.0 đến 1.0. */
    double getDiscountRate();

    /** Áp dụng giảm giá lên giá (đã gồm phụ phí ghế). */
    default double apply(double price) {
        return price * (1 - getDiscountRate());
    }
}
