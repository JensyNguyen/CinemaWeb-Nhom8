package com.cinema.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

/** Khách hàng mua vé, kế thừa từ User. */
@Entity
@Table(name = "customers")
public class Customer extends User {
    @Enumerated(EnumType.STRING)
    @Column(name = "customer_type")
    private CustomerType type;

    protected Customer() {
    }

    public Customer(String id, String fullName, String phone, String email, CustomerType type) {
        super(id, fullName, phone, email);
        this.type = type;
    }

    @Override
    public String getRole() { return "Khách hàng"; }

    public CustomerType getType() { return type; }
    public void setType(CustomerType type) { this.type = type; }
}
