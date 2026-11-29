package com.cinema.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Suất chiếu: một phim chiếu ở một phòng trong một khoảng thời gian, có danh sách ghế riêng. */
@Entity
@Table(name = "showtimes")
public class Showtime {
    @Id
    private String id;
    @ManyToOne
    @JoinColumn(name = "movie_id")
    private Movie movie;
    @ManyToOne
    @JoinColumn(name = "room_id")
    private CinemaRoom room;
    @Column(name = "start_time")
    private LocalDateTime startTime;
    @Column(name = "end_time")
    private LocalDateTime endTime;
    @Column(name = "base_price")
    private double basePrice;
    @OneToMany(mappedBy = "showtime", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("position ASC")
    private List<Seat> seats = new ArrayList<>();

    protected Showtime() {
    }

    public Showtime(String id, Movie movie, CinemaRoom room, LocalDateTime startTime,
                    LocalDateTime endTime, double basePrice) {
        this.id = id;
        this.movie = movie;
        this.room = room;
        this.startTime = startTime;
        this.endTime = endTime;
        this.basePrice = basePrice;
        this.seats.addAll(room.createSeats(this));
    }

    /** Tìm ghế theo số ghế (không phân biệt hoa thường); trả null nếu ghế không tồn tại trong phòng. */
    public Seat findSeat(String number) {
        if (number == null) return null;
        for (Seat s : seats) {
            if (s.getNumber().equalsIgnoreCase(number.trim())) return s;
        }
        return null;
    }

    public List<Seat> getAvailableSeats() {
        List<Seat> result = new ArrayList<>();
        for (Seat s : seats) {
            if (s.isAvailable()) result.add(s);
        }
        return result;
    }

    public boolean hasAvailableSeat() { return !getAvailableSeats().isEmpty(); }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Movie getMovie() { return movie; }
    public void setMovie(Movie movie) { this.movie = movie; }
    public CinemaRoom getRoom() { return room; }
    public void setRoom(CinemaRoom room) { this.room = room; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public double getBasePrice() { return basePrice; }
    public void setBasePrice(double basePrice) { this.basePrice = basePrice; }
    public List<Seat> getSeats() { return seats; }
}
