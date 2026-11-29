package com.cinema.service.payment;

import com.cinema.exception.PaymentException;
import com.cinema.utils.TextUtils;

/** Thanh toán ví điện tử: số dư ví phải đủ (mô phỏng). */
public class EWalletPayment implements PaymentMethod {
    private final String walletName;
    private final double balance;

    public EWalletPayment(String walletName, double balance) {
        this.walletName = (walletName == null || walletName.trim().isEmpty()) ? "Ví" : walletName.trim();
        this.balance = balance;
    }

    @Override public String getName() { return "Ví điện tử (" + walletName + ")"; }

    @Override
    public void pay(double amount) throws PaymentException {
        if (balance < amount) {
            throw new PaymentException("Số dư ví " + walletName + " không đủ: cần " + TextUtils.money(amount)
                    + ", hiện có " + TextUtils.money(balance));
        }
    }
}
