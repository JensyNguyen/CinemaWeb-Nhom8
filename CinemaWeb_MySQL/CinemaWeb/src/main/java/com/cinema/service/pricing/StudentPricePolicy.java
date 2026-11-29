package com.cinema.service.pricing;

/** Sinh viên: giảm 20%. */
public class StudentPricePolicy implements TicketPricePolicy {
    @Override public String getName() { return "Sinh viên (giảm 20%)"; }
    @Override public double getDiscountRate() { return 0.20; }
}
