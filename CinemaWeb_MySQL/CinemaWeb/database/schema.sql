CREATE DATABASE IF NOT EXISTS cinemadb
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cinemadb;

-- Khách hàng (Customer extends User)
CREATE TABLE IF NOT EXISTS customers (
    id            VARCHAR(20)  NOT NULL PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    phone         VARCHAR(15)  NOT NULL,
    email         VARCHAR(100) NOT NULL,
    customer_type VARCHAR(20)  NOT NULL,
    CONSTRAINT chk_customer_type CHECK (customer_type IN ('NORMAL', 'STUDENT', 'VIP'))
) ENGINE=InnoDB;

-- Phim
CREATE TABLE IF NOT EXISTS movies (
    id               VARCHAR(20)  NOT NULL PRIMARY KEY,
    title            VARCHAR(200) NOT NULL,
    genre            VARCHAR(100) NOT NULL,
    duration_minutes INT          NOT NULL,
    age_limit        INT          NOT NULL DEFAULT 0,
    status           VARCHAR(20)  NOT NULL,
    CONSTRAINT chk_movie_duration CHECK (duration_minutes > 0),
    CONSTRAINT chk_movie_status   CHECK (status IN ('SHOWING', 'STOPPED'))
) ENGINE=InnoDB;

-- Phòng chiếu
CREATE TABLE IF NOT EXISTS cinema_rooms (
    id        VARCHAR(20)  NOT NULL PRIMARY KEY,
    name      VARCHAR(100) NOT NULL,
    row_count INT          NOT NULL,
    col_count INT          NOT NULL
) ENGINE=InnoDB;

-- Suất chiếu
CREATE TABLE IF NOT EXISTS showtimes (
    id         VARCHAR(20) NOT NULL PRIMARY KEY,
    movie_id   VARCHAR(20) NOT NULL,
    room_id    VARCHAR(20) NOT NULL,
    start_time DATETIME(6) NOT NULL,
    end_time   DATETIME(6) NOT NULL,
    base_price DOUBLE      NOT NULL,
    CONSTRAINT fk_showtime_movie FOREIGN KEY (movie_id) REFERENCES movies (id),
    CONSTRAINT fk_showtime_room  FOREIGN KEY (room_id)  REFERENCES cinema_rooms (id),
    CONSTRAINT chk_showtime_price CHECK (base_price > 0),
    INDEX idx_showtime_movie (movie_id),
    INDEX idx_showtime_room_time (room_id, start_time)
) ENGINE=InnoDB;

-- Ghế của từng suất chiếu (version: khóa lạc quan chống hai người cùng đặt một ghế)
CREATE TABLE IF NOT EXISTS seats (
    id            VARCHAR(50) NOT NULL PRIMARY KEY,
    seat_number   VARCHAR(10) NOT NULL,
    seat_type     VARCHAR(20) NOT NULL,
    status        VARCHAR(20) NOT NULL,
    seat_position INT         NOT NULL,
    version       BIGINT,
    showtime_id   VARCHAR(20) NOT NULL,
    CONSTRAINT fk_seat_showtime FOREIGN KEY (showtime_id) REFERENCES showtimes (id),
    CONSTRAINT chk_seat_type    CHECK (seat_type IN ('NORMAL', 'VIP', 'DOUBLE')),
    CONSTRAINT chk_seat_status  CHECK (status IN ('AVAILABLE', 'BOOKED')),
    INDEX idx_seat_showtime (showtime_id)
) ENGINE=InnoDB;

-- Vé: UNIQUE(seat_id) là lớp bảo vệ thứ hai của CSDL chống bán trùng ghế
CREATE TABLE IF NOT EXISTS tickets (
    id             VARCHAR(20) NOT NULL PRIMARY KEY,
    customer_id    VARCHAR(20) NOT NULL,
    movie_id       VARCHAR(20) NOT NULL,
    showtime_id    VARCHAR(20) NOT NULL,
    seat_id        VARCHAR(50) NOT NULL,
    final_price    DOUBLE      NOT NULL,
    payment_status VARCHAR(20) NOT NULL,
    created_at     DATETIME(6),
    CONSTRAINT fk_ticket_customer FOREIGN KEY (customer_id) REFERENCES customers (id),
    CONSTRAINT fk_ticket_movie    FOREIGN KEY (movie_id)    REFERENCES movies (id),
    CONSTRAINT fk_ticket_showtime FOREIGN KEY (showtime_id) REFERENCES showtimes (id),
    CONSTRAINT fk_ticket_seat     FOREIGN KEY (seat_id)     REFERENCES seats (id),
    CONSTRAINT uq_ticket_seat     UNIQUE (seat_id),
    CONSTRAINT chk_ticket_price   CHECK (final_price > 0),
    CONSTRAINT chk_ticket_status  CHECK (payment_status IN ('UNPAID', 'PAID')),
    INDEX idx_ticket_customer (customer_id)
) ENGINE=InnoDB;

-- Lịch sử thanh toán (thành công và thất bại).
-- ticket_id KHÔNG đặt khóa ngoại: vé chưa thanh toán có thể bị hủy (xóa) nhưng lịch sử vẫn phải giữ lại.
CREATE TABLE IF NOT EXISTS payments (
    id          VARCHAR(20)  NOT NULL PRIMARY KEY,
    ticket_id   VARCHAR(20)  NOT NULL,
    method_name VARCHAR(100) NOT NULL,
    amount      DOUBLE       NOT NULL,
    paid_at     DATETIME(6)  NOT NULL,
    is_success  BIT(1)       NOT NULL,
    INDEX idx_payment_ticket (ticket_id)
) ENGINE=InnoDB;
