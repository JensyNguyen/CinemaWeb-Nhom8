package com.cinema.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Các lớp chứa kết quả của những câu truy vấn SQL báo cáo (chỉ đọc, hiển thị ra HTML). */
public final class ReportRows {
    private ReportRows() {
    }

    /** Số liệu tổng quan. */
    public static class Summary {
        private final double revenue;
        private final long paidTickets;
        private final long unpaidTickets;
        private final long failedPayments;

        public Summary(double revenue, long paidTickets, long unpaidTickets, long failedPayments) {
            this.revenue = revenue;
            this.paidTickets = paidTickets;
            this.unpaidTickets = unpaidTickets;
            this.failedPayments = failedPayments;
        }

        public double getRevenue() { return revenue; }
        public long getPaidTickets() { return paidTickets; }
        public long getUnpaidTickets() { return unpaidTickets; }
        public long getFailedPayments() { return failedPayments; }
    }

    /** Doanh thu theo phim. */
    public static class MovieRevenue {
        private final String movieTitle;
        private final long ticketCount;
        private final double revenue;

        public MovieRevenue(String movieTitle, long ticketCount, double revenue) {
            this.movieTitle = movieTitle;
            this.ticketCount = ticketCount;
            this.revenue = revenue;
        }

        public String getMovieTitle() { return movieTitle; }
        public long getTicketCount() { return ticketCount; }
        public double getRevenue() { return revenue; }
    }

    /** Doanh thu theo hình thức thanh toán. */
    public static class MethodRevenue {
        private final String methodName;
        private final long transactions;
        private final double total;

        public MethodRevenue(String methodName, long transactions, double total) {
            this.methodName = methodName;
            this.transactions = transactions;
            this.total = total;
        }

        public String getMethodName() { return methodName; }
        public long getTransactions() { return transactions; }
        public double getTotal() { return total; }
    }

    /** Doanh thu theo ngày. */
    public static class DailyRevenue {
        private final LocalDate date;
        private final long transactions;
        private final double total;

        public DailyRevenue(LocalDate date, long transactions, double total) {
            this.date = date;
            this.transactions = transactions;
            this.total = total;
        }

        public LocalDate getDate() { return date; }
        public long getTransactions() { return transactions; }
        public double getTotal() { return total; }
    }

    /** Tình trạng lấp đầy ghế của từng suất chiếu. */
    public static class ShowtimeOccupancy {
        private final String showtimeId;
        private final String movieTitle;
        private final String roomName;
        private final LocalDateTime startTime;
        private final long freeSeats;
        private final long totalSeats;

        public ShowtimeOccupancy(String showtimeId, String movieTitle, String roomName,
                                 LocalDateTime startTime, long freeSeats, long totalSeats) {
            this.showtimeId = showtimeId;
            this.movieTitle = movieTitle;
            this.roomName = roomName;
            this.startTime = startTime;
            this.freeSeats = freeSeats;
            this.totalSeats = totalSeats;
        }

        public String getShowtimeId() { return showtimeId; }
        public String getMovieTitle() { return movieTitle; }
        public String getRoomName() { return roomName; }
        public LocalDateTime getStartTime() { return startTime; }
        public long getFreeSeats() { return freeSeats; }
        public long getTotalSeats() { return totalSeats; }
        public long getSoldSeats() { return totalSeats - freeSeats; }

        /** Tỉ lệ ghế đã đặt (0-100). */
        public int getOccupancyPercent() {
            return totalSeats == 0 ? 0 : (int) Math.round(getSoldSeats() * 100.0 / totalSeats);
        }
    }

    /** Khách hàng chi tiêu nhiều nhất. */
    public static class TopCustomer {
        private final String customerId;
        private final String fullName;
        private final String customerType;
        private final long ticketCount;
        private final double totalSpent;

        public TopCustomer(String customerId, String fullName, String customerType, long ticketCount, double totalSpent) {
            this.customerId = customerId;
            this.fullName = fullName;
            this.customerType = customerType;
            this.ticketCount = ticketCount;
            this.totalSpent = totalSpent;
        }

        public String getCustomerId() { return customerId; }
        public String getFullName() { return fullName; }
        public String getCustomerType() { return customerType; }
        public long getTicketCount() { return ticketCount; }
        public double getTotalSpent() { return totalSpent; }
    }
}
