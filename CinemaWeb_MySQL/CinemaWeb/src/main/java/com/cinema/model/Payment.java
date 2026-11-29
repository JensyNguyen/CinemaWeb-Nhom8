package com.cinema.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Thông tin một lần thanh toán (thành công hoặc thất bại). */
@Entity
@Table(name = "payments")
public class Payment {
    @Id
    private String id;
    @Column(name = "ticket_id")
    private String ticketId;
    @Column(name = "method_name")
    private String methodName;
    private double amount;
    @Column(name = "paid_at")
    private LocalDateTime time;
    @Column(name = "is_success")
    private boolean success;

    protected Payment() {
    }

    public Payment(String id, String ticketId, String methodName, double amount, LocalDateTime time, boolean success) {
        this.id = id;
        this.ticketId = ticketId;
        this.methodName = methodName;
        this.amount = amount;
        this.time = time;
        this.success = success;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTicketId() { return ticketId; }
    public void setTicketId(String ticketId) { this.ticketId = ticketId; }
    public String getMethodName() { return methodName; }
    public void setMethodName(String methodName) { this.methodName = methodName; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public LocalDateTime getTime() { return time; }
    public void setTime(LocalDateTime time) { this.time = time; }
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
}
