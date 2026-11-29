package com.cinema.repository;

import com.cinema.model.Customer;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** Truy xuất bảng khách hàng (Spring Data tự sinh code). */
public interface CustomerRepository extends JpaRepository<Customer, String> {
    @Query("select c.id from Customer c")
    List<String> findAllIds();
}
