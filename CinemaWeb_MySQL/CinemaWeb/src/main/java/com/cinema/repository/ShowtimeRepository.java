package com.cinema.repository;

import com.cinema.model.Showtime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** Truy xuất bảng suất chiếu. */
public interface ShowtimeRepository extends JpaRepository<Showtime, String> {
    List<Showtime> findByMovieIdOrderByStartTimeAsc(String movieId);

    List<Showtime> findByRoomId(String roomId);

    List<Showtime> findAllByOrderByStartTimeAsc();

    @Query("select s.id from Showtime s")
    List<String> findAllIds();
}
