USE cinemadb;

-- 1. Danh sách phim đang chiếu
SELECT id, title, genre, duration_minutes, age_limit
FROM movies
WHERE status = 'SHOWING';

-- 2. Số ghế trống / tổng số ghế của từng suất chiếu
SELECT s.id AS suat_chieu, m.title AS phim, r.name AS phong, s.start_time,
       SUM(st.status = 'AVAILABLE') AS ghe_trong,
       COUNT(*)                     AS tong_ghe
FROM showtimes s
JOIN movies m       ON m.id = s.movie_id
JOIN cinema_rooms r ON r.id = s.room_id
JOIN seats st       ON st.showtime_id = s.id
GROUP BY s.id, m.title, r.name, s.start_time
ORDER BY s.start_time;

-- 3. Các ghế còn trống của một suất chiếu (đổi S001 thành mã suất bạn muốn)
SELECT seat_number, seat_type
FROM seats
WHERE showtime_id = 'S001' AND status = 'AVAILABLE'
ORDER BY seat_position;

-- 4. Toàn bộ vé kèm thông tin khách, phim, ghế
SELECT t.id AS ma_ve, c.full_name AS khach_hang, c.customer_type AS loai_khach,
       m.title AS phim, s.start_time, st.seat_number AS ghe,
       t.final_price AS gia_ve, t.payment_status AS thanh_toan
FROM tickets t
JOIN customers c ON c.id = t.customer_id
JOIN movies m    ON m.id = t.movie_id
JOIN showtimes s ON s.id = t.showtime_id
JOIN seats st    ON st.id = t.seat_id
ORDER BY t.id DESC;

-- 5. Doanh thu theo phim (chỉ tính vé đã thanh toán)
SELECT m.title AS phim, COUNT(*) AS so_ve, SUM(t.final_price) AS doanh_thu
FROM tickets t
JOIN movies m ON m.id = t.movie_id
WHERE t.payment_status = 'PAID'
GROUP BY m.title
ORDER BY doanh_thu DESC;

-- 6. Doanh thu theo ngày thanh toán thành công
SELECT DATE(paid_at) AS ngay, COUNT(*) AS so_giao_dich, SUM(amount) AS tong_tien
FROM payments
WHERE is_success = 1
GROUP BY DATE(paid_at)
ORDER BY ngay DESC;

-- 7. Doanh thu theo hình thức thanh toán
SELECT method_name AS hinh_thuc, COUNT(*) AS so_giao_dich, SUM(amount) AS tong_tien
FROM payments
WHERE is_success = 1
GROUP BY method_name;

-- 8. Các lần thanh toán thất bại
SELECT id, ticket_id, method_name, amount, paid_at
FROM payments
WHERE is_success = 0
ORDER BY paid_at DESC;

-- 9. Khách hàng mua nhiều nhất
SELECT c.id, c.full_name, c.customer_type,
       COUNT(*) AS so_ve, SUM(t.final_price) AS tong_chi
FROM customers c
JOIN tickets t ON t.customer_id = c.id AND t.payment_status = 'PAID'
GROUP BY c.id, c.full_name, c.customer_type
ORDER BY tong_chi DESC
LIMIT 5;

-- 10. Vé chưa thanh toán (đang giữ ghế)
SELECT t.id, c.full_name, st.seat_number, t.final_price, t.created_at
FROM tickets t
JOIN customers c ON c.id = t.customer_id
JOIN seats st    ON st.id = t.seat_id
WHERE t.payment_status = 'UNPAID'
ORDER BY t.created_at;

-- 11. Kiểm tra tính nhất quán: ghế "Đã đặt" nhưng không có vé (kết quả phải rỗng)
SELECT st.id
FROM seats st
LEFT JOIN tickets t ON t.seat_id = st.id
WHERE st.status = 'BOOKED' AND t.id IS NULL;
