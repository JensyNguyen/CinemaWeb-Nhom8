package com.cinema.repository;

import com.cinema.model.Ticket;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** Truy xuất bảng vé. */
public interface TicketRepository extends JpaRepository<Ticket, String> {
    List<Ticket> findByCustomerIdOrderByIdDesc(String customerId);

    List<Ticket> findAllByOrderByIdDesc();

    @Query("select t.id from Ticket t")
    List<String> findAllIds();
}
