package com.cinema.service;

import com.cinema.exception.BusinessException;
import com.cinema.exception.InvalidBookingException;
import com.cinema.exception.InvalidPriceException;
import com.cinema.exception.NotFoundException;
import com.cinema.model.CinemaRoom;
import com.cinema.model.Movie;
import com.cinema.model.Showtime;
import com.cinema.repository.CinemaRoomRepository;
import com.cinema.repository.MovieRepository;
import com.cinema.repository.ShowtimeRepository;
import com.cinema.utils.IdGenerator;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Nghiệp vụ quản lý suất chiếu. */
@Service
@Transactional(rollbackFor = BusinessException.class)
public class ShowtimeService {
    private final ShowtimeRepository showtimeRepository;
    private final MovieRepository movieRepository;
    private final CinemaRoomRepository roomRepository;

    public ShowtimeService(ShowtimeRepository showtimeRepository, MovieRepository movieRepository,
                           CinemaRoomRepository roomRepository) {
        this.showtimeRepository = showtimeRepository;
        this.movieRepository = movieRepository;
        this.roomRepository = roomRepository;
    }

    public Showtime findById(String id) throws NotFoundException {
        return showtimeRepository.findById(id == null ? "" : id.trim())
                .orElseThrow(() -> new NotFoundException("Suất chiếu '" + id + "' không tồn tại"));
    }

    public List<Showtime> findByMovie(String movieId) {
        return showtimeRepository.findByMovieIdOrderByStartTimeAsc(movieId);
    }

    public List<Showtime> findAll() { return showtimeRepository.findAllByOrderByStartTimeAsc(); }

    public List<CinemaRoom> findAllRooms() { return roomRepository.findAll(); }

    /** Tạo suất chiếu mới: thời gian kết thúc = bắt đầu + thời lượng phim; không được trùng giờ trong cùng phòng. */
    public Showtime create(String movieId, String roomId, LocalDateTime start, double basePrice) throws BusinessException {
        Movie movie = movieRepository.findById(movieId == null ? "" : movieId)
                .orElseThrow(() -> new NotFoundException("Phim '" + movieId + "' không tồn tại"));
        CinemaRoom room = roomRepository.findById(roomId == null ? "" : roomId)
                .orElseThrow(() -> new NotFoundException("Phòng chiếu '" + roomId + "' không tồn tại"));
        if (start == null) throw new BusinessException("Chưa nhập thời gian bắt đầu");
        if (!movie.isShowing()) {
            throw new InvalidBookingException("Phim '" + movie.getTitle() + "' đã ngừng chiếu, không thể tạo suất chiếu");
        }
        if (basePrice <= 0) throw new InvalidPriceException("Giá vé cơ bản phải lớn hơn 0");

        LocalDateTime end = start.plusMinutes(movie.getDuration());
        for (Showtime other : showtimeRepository.findByRoomId(room.getId())) {
            if (start.isBefore(other.getEndTime()) && end.isAfter(other.getStartTime())) {
                throw new BusinessException("Phòng " + room.getName() + " đã có suất chiếu " + other.getId()
                        + " trùng khung giờ này");
            }
        }
        String id = IdGenerator.next("S", showtimeRepository.findAllIds(), 3);
        return showtimeRepository.save(new Showtime(id, movie, room, start, end, basePrice));
    }
}
