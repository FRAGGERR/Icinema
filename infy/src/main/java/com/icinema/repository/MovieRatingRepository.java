package com.icinema.repository;

import com.icinema.entity.MovieRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MovieRatingRepository extends JpaRepository<MovieRating, Integer> {
    
    boolean existsByMovieMovieIdAndUserUserId(Integer movieId, Integer userId);

}
