package com.icinema.controller;

import com.icinema.dto.FilterOptionsDTO;
import com.icinema.entity.Movie;
import com.icinema.service.MovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/movies")
@CrossOrigin(origins = "*") // Allow requests from any frontend
public class MovieController {

    @Autowired
    private MovieService movieService;

    // GET: /api/movies
    @GetMapping
    public ResponseEntity<List<Movie>> getAllMovies() {
        List<Movie> movies = movieService.getAllActiveMovies();
        if (movies.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(movies);
    }

    // GET: /api/movies/search
    @GetMapping("/search")
    public ResponseEntity<?> searchMovies(
            @RequestParam(name = "title", required = false) String title,
            @RequestParam(name = "genre", required = false) String genre,
            @RequestParam(name = "language", required = false) String language,
            @RequestParam(name = "minRating", required = false) BigDecimal minRating) {

        List<Movie> movies = movieService.searchMovies(title, genre, language, minRating);

        if (movies == null || movies.isEmpty()) {
            return ResponseEntity.status(404).body("No movies found matching the given criteria.");
        }
        return ResponseEntity.ok(movies);
    }

    // GET: /api/movies/filters
    @GetMapping("/filters")
    public ResponseEntity<FilterOptionsDTO> getFilterOptions() {
        return ResponseEntity.ok(movieService.getFilterOptions());
    }

    // GET: /api/movies/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Movie> getMovieById(@PathVariable("id") Integer movieId) {
        Movie movie = movieService.getMovieById(movieId);
        if (movie != null) {
            return ResponseEntity.ok(movie);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // POST: /api/movies/{id}/rating
    @PostMapping("/{id}/rating")
    public ResponseEntity<?> addMovieRating(@PathVariable("id") Integer movieId,
            @javax.validation.Valid @RequestBody com.icinema.dto.RatingRequestDTO payload) {
        try {
            if (payload.getUserId() == null || payload.getRating() == null) {
                return ResponseEntity.badRequest()
                        .body("The 'userId' and 'rating' keys are strictly required in the JSON body.");
            }
            Movie updatedMovie = movieService.addMovieRating(movieId, payload);
            if (updatedMovie != null) {
                return ResponseEntity
                        .ok(java.util.Collections.singletonMap("message", "Rating submitted successfully!"));
            } else {
                return ResponseEntity.status(404).body("Movie not found.");
            }
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("An unexpected error occurred processing your review.");
        }
    }
}
