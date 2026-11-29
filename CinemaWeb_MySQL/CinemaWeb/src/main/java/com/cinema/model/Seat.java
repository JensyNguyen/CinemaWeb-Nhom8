package com.cinema.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/**
 * Ghế của một suất chiếu. Trường version (optimistic locking) giúp CSDL chặn
 * trường hợp hai người cùng đặt một ghế tại cùng thời điểm.
 */
@Entity
@Table(name = "seats")
public class Seat {
    @Id
    private String id;
    @Column(name = "seat_number")
    private String number;
    @Enumerated(EnumType.STRING)
    @Column(name = "seat_type")
    private SeatType type;
    @Enumerated(EnumType.STRING)
    private SeatStatus status;
    @Column(name = "seat_position")
    private int position;
    @Version
    private Long version;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "showtime_id")
    private Showtime showtime;

    protected Seat() {
    }

    public Seat(String id, String number, SeatType type, int position, Showtime showtime) {
        this.id = id;
        this.number = number;
        this.type = type;
        this.position = position;
        this.showtime = showtime;
        this.status = SeatStatus.AVAILABLE;
    }

    public boolean isAvailable() { return status == SeatStatus.AVAILABLE; }

    /** Đánh dấu ghế đã đặt; chặn đặt trùng ở mức model. */
    public void book() {
        if (status == SeatStatus.BOOKED) {
            throw new IllegalStateException("Ghế " + number + " đã được đặt");
        }
        status = SeatStatus.BOOKED;
    }

    /** Trả ghế về trạng thái còn trống (khi hủy vé). */
    public void release() { status = SeatStatus.AVAILABLE; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNumber() { return number; }
    public void setNumber(String number) { this.number = number; }
    public SeatType getType() { return type; }
    public void setType(SeatType type) { this.type = type; }
    public SeatStatus getStatus() { return status; }
    public void setStatus(SeatStatus status) { this.status = status; }
    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }
    public Showtime getShowtime() { return showtime; }
    public void setShowtime(Showtime showtime) { this.showtime = showtime; }
}
