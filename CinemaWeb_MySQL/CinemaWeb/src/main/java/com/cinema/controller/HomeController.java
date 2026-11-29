package com.cinema.controller;

import com.cinema.exception.NotFoundException;
import com.cinema.model.Movie;
import com.cinema.service.MovieService;
import com.cinema.service.ShowtimeService;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Trang chủ: danh sách phim, tìm phim, xem suất chiếu của phim. */
@Controller
public class HomeController {
    private final MovieService movieService;
    private final ShowtimeService showtimeService;

    public HomeController(MovieService movieService, ShowtimeService showtimeService) {
        this.movieService = movieService;
        this.showtimeService = showtimeService;
    }

    @GetMapping("/")
    public String home(@RequestParam(required = false) String keyword, Model model) {
        boolean searching = keyword != null && !keyword.trim().isEmpty();
        List<Movie> movies = searching ? movieService.searchByTitle(keyword) : movieService.getShowingMovies();
        model.addAttribute("movies", movies);
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("searching", searching);
        return "index";
    }

    @GetMapping("/movies/{id}/showtimes")
    public String showtimes(@PathVariable String id, Model model, RedirectAttributes ra) {
        try {
            Movie movie = movieService.findById(id);
            model.addAttribute("movie", movie);
            model.addAttribute("showtimes", showtimeService.findByMovie(id));
            return "showtimes";
        } catch (NotFoundException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/";
        }
    }
}
