package com.cinema.service.pricing;

/** Khách thường: không giảm giá. */
public class NormalCustomerPricePolicy implements TicketPricePolicy {
    @Override public String getName() { return "Khách thường (không giảm)"; }
    @Override public double getDiscountRate() { return 0.0; }
}
