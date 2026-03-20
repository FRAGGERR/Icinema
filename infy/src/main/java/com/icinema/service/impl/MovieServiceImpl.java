package com.icinema.service.impl;

import com.icinema.dto.FilterOptionsDTO;
import com.icinema.entity.Movie;
import com.icinema.repository.MovieRepository;
import com.icinema.service.MovieService;
import com.icinema.entity.MovieRating;
import com.icinema.entity.User;
import com.icinema.repository.MovieRatingRepository;
import com.icinema.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;

@Service
public class MovieServiceImpl implements MovieService {

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private MovieRatingRepository movieRatingRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public List<Movie> getAllActiveMovies() {
        return movieRepository.findByIsActiveTrue();
    }

    @Override
    public Movie getMovieById(Integer movieId) {
        return movieRepository.findById(movieId).orElse(null);
    }
    
    @Override
    public List<Movie> searchMovies(String title, String genre, String language, BigDecimal minRating) {
        return movieRepository.searchMovies(title, genre, language, minRating);
    }

    @Override
    public FilterOptionsDTO getFilterOptions() {
        List<String> genres = movieRepository.findDistinctGenres();
        List<String> languages = movieRepository.findDistinctLanguages();
        List<String> ratings = Arrays.asList("4+", "3+", "2+", "1+");
        return new FilterOptionsDTO(genres, languages, ratings);
    }
    
    @Override
    @Transactional
    public Movie addMovieRating(Integer movieId, com.icinema.dto.RatingRequestDTO request) {
        if (request.getRating() == null || request.getRating() < 1 || request.getRating() > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        
        Movie movie = getMovieById(movieId);
        if (movie == null) {
            return null;
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid User ID"));

        if (movieRatingRepository.existsByMovieMovieIdAndUserUserId(movieId, user.getUserId())) {
            throw new IllegalStateException("You have already rated this movie.");
        }

        MovieRating ratingObj = new MovieRating();
        ratingObj.setMovie(movie);
        ratingObj.setUser(user);
        ratingObj.setRating(request.getRating());
        ratingObj.setReview(request.getReview());
        ratingObj.setReviewComments(request.getReviewComments());
        
        if (request.getRatedAt() != null) {
            try {
                ratingObj.setRatedAt(java.sql.Date.valueOf(request.getRatedAt()));
            } catch (IllegalArgumentException e) {
                // Ignore invalid date format or handle as needed
            }
        }
        
        ratingObj.setRatingDate(new java.sql.Date(System.currentTimeMillis()));

        movieRatingRepository.save(ratingObj);

        BigDecimal currentAvg = movie.getAvgRating() != null ? movie.getAvgRating() : BigDecimal.ZERO;
        int currentCount = movie.getRatingCount() != null ? movie.getRatingCount() : 0;

        // Calculate new average
        double totalScore = (currentAvg.doubleValue() * currentCount) + request.getRating();
        int newCount = currentCount + 1;
        double newAvg = totalScore / newCount;

        movie.setAvgRating(BigDecimal.valueOf(newAvg).setScale(1, RoundingMode.HALF_UP));
        movie.setRatingCount(newCount);

        return movieRepository.save(movie);
    }
}
