package com.cinema.service.pricing;

/** Thành viên VIP: giảm 15%. */
public class VipPricePolicy implements TicketPricePolicy {
    @Override public String getName() { return "Thành viên VIP (giảm 15%)"; }
    @Override public double getDiscountRate() { return 0.15; }
}
