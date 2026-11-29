package com.cinema.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Phiếu đặt vé (không lưu CSDL): gom các vé của một lần đặt nhiều ghế. */
public class Booking {
    private final String id;
    private final Customer customer;
    private final Showtime showtime;
    private final List<Ticket> tickets;
    private final LocalDateTime createdAt;

    public Booking(Customer customer, Showtime showtime, List<Ticket> tickets) {
        this.id = "BK" + System.currentTimeMillis();
        this.customer = customer;
        this.showtime = showtime;
        this.tickets = new ArrayList<>(tickets);
        this.createdAt = LocalDateTime.now();
    }

    public double getTotalPrice() {
        double total = 0;
        for (Ticket t : tickets) total += t.getFinalPrice();
        return total;
    }

    public String getId() { return id; }
    public Customer getCustomer() { return customer; }
    public Showtime getShowtime() { return showtime; }
    public List<Ticket> getTickets() { return tickets; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
