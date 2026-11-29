package com.cinema.service;

import com.cinema.exception.BusinessException;
import com.cinema.exception.NotFoundException;
import com.cinema.model.Movie;
import com.cinema.model.MovieStatus;
import com.cinema.repository.MovieRepository;
import com.cinema.utils.IdGenerator;
import com.cinema.utils.TextUtils;
import com.cinema.utils.Validator;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Nghiệp vụ quản lý phim. */
@Service
@Transactional(rollbackFor = BusinessException.class)
public class MovieService {
    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public List<Movie> findAll() { return movieRepository.findAll(); }

    /** Danh sách phim đang chiếu. */
    public List<Movie> getShowingMovies() { return movieRepository.findByStatus(MovieStatus.SHOWING); }

    /** Tìm phim theo tên (không phân biệt hoa thường, không phân biệt dấu). */
    public List<Movie> searchByTitle(String keyword) {
        String key = TextUtils.removeAccents(keyword).trim();
        List<Movie> result = new ArrayList<>();
        for (Movie m : movieRepository.findAll()) {
            if (TextUtils.removeAccents(m.getTitle()).contains(key)) result.add(m);
        }
        return result;
    }

    public Movie findById(String id) throws NotFoundException {
        return movieRepository.findById(id == null ? "" : id.trim())
                .orElseThrow(() -> new NotFoundException("Phim '" + id + "' không tồn tại"));
    }

    public Movie addMovie(String title, String genre, int duration, int ageLimit) throws BusinessException {
        Validator.requireNotBlank(title, "Tên phim");
        Validator.requireNotBlank(genre, "Thể loại");
        Validator.requirePositive(duration, "Thời lượng");
        if (ageLimit < 0) throw new BusinessException("Độ tuổi cho phép không được âm");
        String id = IdGenerator.next("M", movieRepository.findAllIds(), 3);
        return movieRepository.save(new Movie(id, title.trim(), genre.trim(), duration, ageLimit, MovieStatus.SHOWING));
    }

    /** Chuyển phim giữa "Đang chiếu" và "Ngừng chiếu". */
    public Movie toggleStatus(String id) throws NotFoundException {
        Movie m = findById(id);
        m.setStatus(m.isShowing() ? MovieStatus.STOPPED : MovieStatus.SHOWING);
        return m;
    }
}
