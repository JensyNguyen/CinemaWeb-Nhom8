package com.cinema.service.pricing;

import com.cinema.model.CustomerType;

/** Chọn chính sách giá phù hợp với loại khách hàng. */
public final class PricePolicyFactory {
    private PricePolicyFactory() {
    }

    public static TicketPricePolicy getPolicy(CustomerType type) {
        switch (type) {
            case STUDENT: return new StudentPricePolicy();
            case VIP: return new VipPricePolicy();
            default: return new NormalCustomerPricePolicy();
        }
    }
}
