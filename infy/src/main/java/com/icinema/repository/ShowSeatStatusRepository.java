package com.icinema.repository;

import com.icinema.entity.ShowSeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShowSeatStatusRepository extends JpaRepository<ShowSeatStatus, Integer> {
    
    // Count exact number of seats physically available for a show right now
    int countByShowShowIdAndStatus(Integer showId, String status);

    // Fetch all seats and their availability status mapped to this specific show
    List<ShowSeatStatus> findByShowShowId(Integer showId);

    // Fetch a specific seat status map for a show
    java.util.Optional<ShowSeatStatus> findByShowShowIdAndSeatSeatId(Integer showId, Integer seatId);

}
