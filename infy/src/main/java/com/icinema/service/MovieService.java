package com.icinema.service;

import com.icinema.entity.Movie;
import com.icinema.dto.FilterOptionsDTO;
import java.math.BigDecimal;
import java.util.List;

public interface MovieService {
    
    List<Movie> getAllActiveMovies();
    
    Movie getMovieById(Integer movieId);
    
    List<Movie> searchMovies(String title, String genre, String language, BigDecimal minRating);
    
    FilterOptionsDTO getFilterOptions();
    
    Movie addMovieRating(Integer movieId, com.icinema.dto.RatingRequestDTO ratingRequest);
    
}
