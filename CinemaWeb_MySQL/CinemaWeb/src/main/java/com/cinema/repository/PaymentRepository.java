package com.cinema.repository;

import com.cinema.model.Payment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** Truy xuất bảng lịch sử thanh toán. */
public interface PaymentRepository extends JpaRepository<Payment, String> {
    @Query("select p.id from Payment p")
    List<String> findAllIds();
}
