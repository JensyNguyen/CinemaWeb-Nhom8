package com.cinema.repository;

import com.cinema.dto.ReportRows.DailyRevenue;
import com.cinema.dto.ReportRows.MethodRevenue;
import com.cinema.dto.ReportRows.MovieRevenue;
import com.cinema.dto.ReportRows.ShowtimeOccupancy;
import com.cinema.dto.ReportRows.Summary;
import com.cinema.dto.ReportRows.TopCustomer;
import com.cinema.model.CustomerType;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Truy vấn báo cáo bằng SQL thuần (JdbcTemplate). Các câu SQL dùng cú pháp chuẩn
 * nên chạy được trên cả H2 và MySQL. Tên bảng/cột lấy từ database/schema.sql.
 */
@Repository
public class ReportRepository {

    public static final String SQL_SUMMARY = """
            SELECT SUM(CASE WHEN payment_status = 'PAID'   THEN final_price ELSE 0 END) AS revenue,
                   SUM(CASE WHEN payment_status = 'PAID'   THEN 1 ELSE 0 END)           AS paid_tickets,
                   SUM(CASE WHEN payment_status = 'UNPAID' THEN 1 ELSE 0 END)           AS unpaid_tickets
            FROM tickets""";

    public static final String SQL_FAILED_PAYMENTS = """
            SELECT COUNT(*) FROM payments WHERE is_success = FALSE""";

    public static final String SQL_REVENUE_BY_MOVIE = """
            SELECT m.title, COUNT(*) AS ticket_count, SUM(t.final_price) AS revenue
            FROM tickets t
            JOIN movies m ON m.id = t.movie_id
            WHERE t.payment_status = 'PAID'
            GROUP BY m.title
            ORDER BY revenue DESC""";

    public static final String SQL_REVENUE_BY_METHOD = """
            SELECT method_name, COUNT(*) AS transactions, SUM(amount) AS total
            FROM payments
            WHERE is_success = TRUE
            GROUP BY method_name
            ORDER BY total DESC""";

    public static final String SQL_REVENUE_BY_DAY = """
            SELECT CAST(paid_at AS DATE) AS pay_date, COUNT(*) AS transactions, SUM(amount) AS total
            FROM payments
            WHERE is_success = TRUE
            GROUP BY CAST(paid_at AS DATE)
            ORDER BY pay_date DESC""";

    public static final String SQL_OCCUPANCY = """
            SELECT s.id, m.title, r.name AS room_name, s.start_time,
                   SUM(CASE WHEN st.status = 'AVAILABLE' THEN 1 ELSE 0 END) AS free_seats,
                   COUNT(*) AS total_seats
            FROM showtimes s
            JOIN movies m       ON m.id = s.movie_id
            JOIN cinema_rooms r ON r.id = s.room_id
            JOIN seats st       ON st.showtime_id = s.id
            GROUP BY s.id, m.title, r.name, s.start_time
            ORDER BY s.start_time""";

    public static final String SQL_TOP_CUSTOMERS = """
            SELECT c.id, c.full_name, c.customer_type,
                   COUNT(*) AS ticket_count, SUM(t.final_price) AS total_spent
            FROM customers c
            JOIN tickets t ON t.customer_id = c.id
            WHERE t.payment_status = 'PAID'
            GROUP BY c.id, c.full_name, c.customer_type
            ORDER BY total_spent DESC
            LIMIT 5""";

    private final JdbcTemplate jdbc;

    public ReportRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Summary getSummary() {
        Long failed = jdbc.queryForObject(SQL_FAILED_PAYMENTS, Long.class);
        long failedCount = failed == null ? 0 : failed;
        return jdbc.queryForObject(SQL_SUMMARY, (rs, i) -> new Summary(
                rs.getDouble("revenue"), rs.getLong("paid_tickets"), rs.getLong("unpaid_tickets"), failedCount));
    }

    public List<MovieRevenue> revenueByMovie() {
        return jdbc.query(SQL_REVENUE_BY_MOVIE, (rs, i) -> new MovieRevenue(
                rs.getString("title"), rs.getLong("ticket_count"), rs.getDouble("revenue")));
    }

    public List<MethodRevenue> revenueByMethod() {
        return jdbc.query(SQL_REVENUE_BY_METHOD, (rs, i) -> new MethodRevenue(
                rs.getString("method_name"), rs.getLong("transactions"), rs.getDouble("total")));
    }

    public List<DailyRevenue> revenueByDay() {
        return jdbc.query(SQL_REVENUE_BY_DAY, (rs, i) -> new DailyRevenue(
                rs.getDate("pay_date").toLocalDate(), rs.getLong("transactions"), rs.getDouble("total")));
    }

    public List<ShowtimeOccupancy> occupancy() {
        return jdbc.query(SQL_OCCUPANCY, (rs, i) -> new ShowtimeOccupancy(
                rs.getString("id"), rs.getString("title"), rs.getString("room_name"),
                rs.getTimestamp("start_time").toLocalDateTime(),
                rs.getLong("free_seats"), rs.getLong("total_seats")));
    }

    public List<TopCustomer> topCustomers() {
        return jdbc.query(SQL_TOP_CUSTOMERS, (rs, i) -> new TopCustomer(
                rs.getString("id"), rs.getString("full_name"),
                CustomerType.valueOf(rs.getString("customer_type")).getDisplayName(),
                rs.getLong("ticket_count"), rs.getDouble("total_spent")));
    }
}
