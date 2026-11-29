package com.cinema.exception;

/** Thanh toán thất bại. */
public class PaymentException extends BusinessException {
    public PaymentException(String message) {
        super(message);
    }
}
