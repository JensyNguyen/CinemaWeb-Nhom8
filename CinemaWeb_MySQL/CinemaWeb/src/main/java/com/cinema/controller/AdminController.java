package com.cinema.controller;

import com.cinema.exception.BusinessException;
import com.cinema.service.MovieService;
import com.cinema.service.ShowtimeService;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Trang quản lý của nhân viên rạp: thêm phim, đổi trạng thái phim, thêm suất chiếu. */
@Controller
public class AdminController {
    private final MovieService movieService;
    private final ShowtimeService showtimeService;

    public AdminController(MovieService movieService, ShowtimeService showtimeService) {
        this.movieService = movieService;
        this.showtimeService = showtimeService;
    }

    @GetMapping("/admin/movies")
    public String movies(Model model) {
        model.addAttribute("movies", movieService.findAll());
        return "admin-movies";
    }

    @PostMapping("/admin/movies")
    public String addMovie(@RequestParam String title, @RequestParam String genre,
                           @RequestParam int duration, @RequestParam int ageLimit,
                           RedirectAttributes ra) {
        try {
            var m = movieService.addMovie(title, genre, duration, ageLimit);
            ra.addFlashAttribute("success", "Đã thêm phim " + m.getId() + " - " + m.getTitle());
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/movies";
    }

    @PostMapping("/admin/movies/{id}/toggle")
    public String toggle(@PathVariable String id, RedirectAttributes ra) {
        try {
            var m = movieService.toggleStatus(id);
            ra.addFlashAttribute("success", "Phim " + m.getTitle() + " chuyển sang: " + m.getStatus().getDisplayName());
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/movies";
    }

    @GetMapping("/admin/showtimes")
    public String showtimes(Model model) {
        model.addAttribute("showtimes", showtimeService.findAll());
        model.addAttribute("movies", movieService.getShowingMovies());
        model.addAttribute("rooms", showtimeService.findAllRooms());
        return "admin-showtimes";
    }

    @PostMapping("/admin/showtimes")
    public String addShowtime(@RequestParam String movieId, @RequestParam String roomId,
                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
                              @RequestParam double basePrice, RedirectAttributes ra) {
        try {
            var s = showtimeService.create(movieId, roomId, startTime, basePrice);
            ra.addFlashAttribute("success", "Đã tạo suất chiếu " + s.getId());
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/showtimes";
    }
}
