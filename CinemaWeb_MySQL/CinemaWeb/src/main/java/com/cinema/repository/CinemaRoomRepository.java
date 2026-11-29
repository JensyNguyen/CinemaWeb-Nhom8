package com.cinema.repository;

import com.cinema.model.CinemaRoom;
import org.springframework.data.jpa.repository.JpaRepository;

/** Truy xuất bảng phòng chiếu. */
public interface CinemaRoomRepository extends JpaRepository<CinemaRoom, String> {
}
