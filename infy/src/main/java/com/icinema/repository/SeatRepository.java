package com.icinema.repository;

import com.icinema.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Integer> {

    // Spring Data JPA automatically implements findAllById(Iterable<ID> ids)
    // which corresponds exactly to our specific selected Seat IDs sum calculation
    // 100%

}
