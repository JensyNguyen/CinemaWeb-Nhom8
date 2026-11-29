package com.cinema.repository;

import com.cinema.model.Movie;
import com.cinema.model.MovieStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** Truy xuất bảng phim. */
public interface MovieRepository extends JpaRepository<Movie, String> {
    List<Movie> findByStatus(MovieStatus status);

    @Query("select m.id from Movie m")
    List<String> findAllIds();
}
