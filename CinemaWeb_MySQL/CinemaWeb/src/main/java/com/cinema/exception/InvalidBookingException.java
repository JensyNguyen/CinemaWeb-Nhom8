package com.cinema.exception;

/** Vi phạm quy tắc đặt vé (phim ngừng chiếu, ghế đã đặt, hết chỗ...). */
public class InvalidBookingException extends BusinessException {
    public InvalidBookingException(String message) {
        super(message);
    }
}
