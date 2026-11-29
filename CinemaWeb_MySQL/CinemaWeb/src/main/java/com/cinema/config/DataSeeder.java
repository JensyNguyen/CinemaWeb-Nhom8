package com.cinema.config;

import com.cinema.model.CinemaRoom;
import com.cinema.model.Customer;
import com.cinema.model.CustomerType;
import com.cinema.model.Movie;
import com.cinema.model.MovieStatus;
import com.cinema.model.Showtime;
import com.cinema.repository.CinemaRoomRepository;
import com.cinema.repository.CustomerRepository;
import com.cinema.repository.MovieRepository;
import com.cinema.repository.ShowtimeRepository;
import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Tạo dữ liệu mẫu trong lần chạy đầu tiên (khi CSDL còn trống). */
@Component
public class DataSeeder implements CommandLineRunner {
    private final CustomerRepository customerRepository;
    private final MovieRepository movieRepository;
    private final CinemaRoomRepository roomRepository;
    private final ShowtimeRepository showtimeRepository;

    public DataSeeder(CustomerRepository customerRepository, MovieRepository movieRepository,
                      CinemaRoomRepository roomRepository, ShowtimeRepository showtimeRepository) {
        this.customerRepository = customerRepository;
        this.movieRepository = movieRepository;
        this.roomRepository = roomRepository;
        this.showtimeRepository = showtimeRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (movieRepository.count() > 0) return;

        customerRepository.save(new Customer("C001", "Nguyễn Văn An", "0901234567", "an@gmail.com", CustomerType.NORMAL));
        customerRepository.save(new Customer("C002", "Trần Thị Bình", "0912345678", "binh@sv.edu.vn", CustomerType.STUDENT));
        customerRepository.save(new Customer("C003", "Lê Hoàng Cường", "0923456789", "cuong@gmail.com", CustomerType.VIP));

        Movie m1 = movieRepository.save(new Movie("M001", "Biệt đội săn ma", "Hành động", 120, 13, MovieStatus.SHOWING));
        Movie m2 = movieRepository.save(new Movie("M002", "Hành trình vũ trụ", "Khoa học viễn tưởng", 135, 16, MovieStatus.SHOWING));
        Movie m3 = movieRepository.save(new Movie("M003", "Chuyện tình mùa thu", "Tình cảm", 105, 0, MovieStatus.STOPPED));

        CinemaRoom r1 = roomRepository.save(new CinemaRoom("R01", "Phòng 1", 5, 8));
        CinemaRoom r2 = roomRepository.save(new CinemaRoom("R02", "Phòng 2", 4, 6));

        LocalDateTime day = LocalDateTime.now().plusDays(1).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime s1 = day.withHour(18);
        LocalDateTime s2 = day.withHour(20);
        LocalDateTime s3 = day.withHour(14);
        LocalDateTime s4 = day.plusDays(1).withHour(19);
        showtimeRepository.save(new Showtime("S001", m1, r1, s1, s1.plusMinutes(120), 80000));
        showtimeRepository.save(new Showtime("S002", m2, r2, s2, s2.plusMinutes(135), 100000));
        // Suất chiếu của phim đã ngừng chiếu: dùng để kiểm tra business rule
        showtimeRepository.save(new Showtime("S003", m3, r2, s3, s3.plusMinutes(105), 70000));
        showtimeRepository.save(new Showtime("S004", m1, r1, s4, s4.plusMinutes(120), 80000));
    }
}
