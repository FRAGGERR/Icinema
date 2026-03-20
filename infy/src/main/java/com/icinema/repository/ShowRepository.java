package com.icinema.repository;

import com.icinema.entity.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.List;

@Repository
public interface ShowRepository extends JpaRepository<Show, Integer> {

    @Query("SELECT s FROM Show s " +
           "JOIN FETCH s.screen sc " +
           "JOIN FETCH sc.theatre t " +
           "WHERE s.movie.movieId = :movieId " +
           "AND s.status = 'ACTIVE' " +
           "AND (:showDate IS NULL OR s.showDate = :showDate) " +
           "ORDER BY t.name, s.showTime ASC")
    List<Show> findActiveShowsForMovie(@Param("movieId") Integer movieId, @Param("showDate") Date showDate);

}
