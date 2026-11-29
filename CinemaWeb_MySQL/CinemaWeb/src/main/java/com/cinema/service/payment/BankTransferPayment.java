package com.cinema.service.payment;

import com.cinema.exception.PaymentException;

/** Thanh toán chuyển khoản: số tài khoản phải gồm 8-16 chữ số (mô phỏng). */
public class BankTransferPayment implements PaymentMethod {
    private final String accountNumber;

    public BankTransferPayment(String accountNumber) { this.accountNumber = accountNumber; }

    @Override public String getName() { return "Chuyển khoản"; }

    @Override
    public void pay(double amount) throws PaymentException {
        if (accountNumber == null || !accountNumber.trim().matches("\\d{8,16}")) {
            throw new PaymentException("Số tài khoản không hợp lệ (cần 8-16 chữ số)");
        }
    }
}
