package com.cinema.service.payment;

import com.cinema.exception.PaymentException;
import com.cinema.utils.TextUtils;

/** Thanh toán tiền mặt: số tiền khách đưa phải đủ. */
public class CashPayment implements PaymentMethod {
    private final double cashGiven;

    public CashPayment(double cashGiven) { this.cashGiven = cashGiven; }

    @Override public String getName() { return "Tiền mặt"; }

    @Override
    public void pay(double amount) throws PaymentException {
        if (cashGiven < amount) {
            throw new PaymentException("Tiền mặt không đủ: cần " + TextUtils.money(amount)
                    + ", khách đưa " + TextUtils.money(cashGiven));
        }
    }
}
