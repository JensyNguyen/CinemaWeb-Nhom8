package com.cinema.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

/** Phòng chiếu: rows hàng, mỗi hàng cols ghế. Hàng cuối là ghế đôi, kế cuối là ghế VIP. */
@Entity
@Table(name = "cinema_rooms")
public class CinemaRoom {
    @Id
    private String id;
    private String name;
    @Column(name = "row_count")
    private int rows;
    @Column(name = "col_count")
    private int cols;

    protected CinemaRoom() {
    }

    public CinemaRoom(String id, String name, int rows, int cols) {
        this.id = id;
        this.name = name;
        this.rows = rows;
        this.cols = cols;
    }

    /** Tạo bộ ghế mới (tất cả còn trống) cho một suất chiếu. */
    public List<Seat> createSeats(Showtime showtime) {
        List<Seat> seats = new ArrayList<>();
        int position = 0;
        for (int r = 0; r < rows; r++) {
            char row = (char) ('A' + r);
            SeatType type = (r == rows - 1) ? SeatType.DOUBLE : (r == rows - 2 ? SeatType.VIP : SeatType.NORMAL);
            for (int c = 1; c <= cols; c++) {
                String number = "" + row + c;
                seats.add(new Seat(showtime.getId() + "-" + number, number, type, position++, showtime));
            }
        }
        return seats;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getRows() { return rows; }
    public void setRows(int rows) { this.rows = rows; }
    public int getCols() { return cols; }
    public void setCols(int cols) { this.cols = cols; }
}
