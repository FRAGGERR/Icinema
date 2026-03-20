package com.icinema.repository;

import com.icinema.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Integer> {
    
    List<Movie> findByIsActiveTrue();
    
    @Query("SELECT m FROM Movie m WHERE m.isActive = true " +
           "AND (:title IS NULL OR LOWER(m.title) LIKE LOWER(CONCAT('%', :title, '%'))) " +
           "AND (:genre IS NULL OR LOWER(m.genre) = LOWER(:genre)) " +
           "AND (:language IS NULL OR LOWER(m.language) = LOWER(:language)) " +
           "AND (:minRating IS NULL OR m.avgRating >= :minRating) " +
           "ORDER BY m.avgRating DESC")
    List<Movie> searchMovies(@Param("title") String title, 
                             @Param("genre") String genre, 
                             @Param("language") String language, 
                             @Param("minRating") BigDecimal minRating);
                             
    @Query("SELECT DISTINCT m.genre FROM Movie m WHERE m.isActive = true AND m.genre IS NOT NULL")
    List<String> findDistinctGenres();

    @Query("SELECT DISTINCT m.language FROM Movie m WHERE m.isActive = true AND m.language IS NOT NULL")
    List<String> findDistinctLanguages();
    
}
