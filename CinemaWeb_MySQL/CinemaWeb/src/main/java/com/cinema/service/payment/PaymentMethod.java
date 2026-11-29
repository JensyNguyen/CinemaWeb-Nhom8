package com.cinema.service.payment;

import com.cinema.exception.PaymentException;

/** Interface mô tả hành vi thanh toán; mỗi hình thức tự kiểm tra điều kiện của mình. */
public interface PaymentMethod {
    String getName();

    /** Thực hiện thanh toán, ném PaymentException nếu thất bại. */
    void pay(double amount) throws PaymentException;
}
