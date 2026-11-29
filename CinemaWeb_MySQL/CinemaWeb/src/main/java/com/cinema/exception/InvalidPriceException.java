package com.cinema.exception;

/** Giá vé không hợp lệ (nhỏ hơn hoặc bằng 0). */
public class InvalidPriceException extends BusinessException {
    public InvalidPriceException(String message) {
        super(message);
    }
}
